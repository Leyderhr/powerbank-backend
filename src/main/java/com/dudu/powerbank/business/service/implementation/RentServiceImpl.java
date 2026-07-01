package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.exception.BusinessRuleViolationException;
import com.dudu.powerbank.business.exception.ResourceNotFoundException;
import com.dudu.powerbank.business.persistence.entity.*;
import com.dudu.powerbank.business.persistence.repository.*;
import com.dudu.powerbank.business.presentation.dto.*;
import com.dudu.powerbank.business.service.interfaces.IRentService;
import com.dudu.powerbank.protocol.iot.message.reply.Hole;
import com.dudu.powerbank.protocol.service.mqtt.CheckMqttService;
import com.dudu.powerbank.protocol.service.mqtt.PupupSnMqttService;
import com.dudu.powerbank.protocol.vo.MqttVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class RentServiceImpl implements IRentService {

    private final IRentRepository rentRepository;
    private final IPricingConfigRepository pricingConfigRepository;
    private final ICabinetRepository cabinetRepository;
    private final IPowerbankRepository powerbankRepository;
    private final IUserRepository userRepository;
    private final IRentalPointRepository rentalPointRepository;
    private final PromotionServiceImpl promotionServiceImpl;
    private final AppliedPromotionServiceImpl appliedPromotionServiceImpl;
    private final CheckMqttService checkMqttService;
    private final PupupSnMqttService pupupSnMqttService;
    private final ModelMapper modelMapper;
    private final TransactionTemplate transactionTemplate;

    // ==================== ASYNC RENT CREATION ====================

    @Async("MqttTaskExecutor")
    public CompletableFuture<RentDTO.RentResponseDTO> saveRentAsync(RentDTO.RentCreateDTO rentDTO, String cabinetId) {
        log.info("Async rent creation started - cabinetId: {}, requestedPowerbanks: {}, requestedHours: {}",
                cabinetId, rentDTO.getCantPowerbank(), rentDTO.getCantHours());

        return CompletableFuture.supplyAsync(() -> {
            try {
                // 1. Preparar datos (rápido, sin MQTT)
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String username = authentication.getName();
                UserEntity user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                CabinetEntity cabinet = cabinetRepository.findByImei(cabinetId)
                        .orElseThrow(() -> new ResourceNotFoundException("Cabinet not found"));

                // 2. Enviar comando MQTT y esperar respuesta
                log.debug("Sending MQTT check to cabinet: {}", cabinet.getImei());
                checkMqttService.sendMessage(cabinet.getImei(), "123", true);
                MqttVO.CheckVO reply = null;
                long deadline = System.currentTimeMillis() + 8000;
                while (System.currentTimeMillis() < deadline) {
                    reply = checkMqttService.replyMessage(cabinet.getImei(), "123");
                    if (reply != null && reply.isSuccess()) break;
                    try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                }
                if (reply == null || !reply.isSuccess()) {
                    throw new BusinessRuleViolationException("No response from cabinet or check failed");
                }

                List<Hole> availableHoles = reply.getCheckReply().getHoleList().stream()
                        .filter(h -> h.getPowerbankSn() != null && !h.getPowerbankSn().isEmpty())
                        .toList();

                int powerbanksToRent = Math.min(rentDTO.getCantPowerbank(), availableHoles.size());
                if (powerbanksToRent == 0) {
                    throw new BusinessRuleViolationException("Cabinet has no available power banks");
                }

                // 3. Popup de cada powerbank
                List<PowerbankEntity> rentedPowerbanks = new ArrayList<>();
                for (int i = 0; i < powerbanksToRent; i++) {
                    String sn = availableHoles.get(i).getPowerbankSn();
                    pupupSnMqttService.sendMessage(cabinet.getImei(), "123", sn);
                    Thread.sleep(2000);
                    PowerbankEntity powerbank = powerbankRepository.findBySerialNumber(sn)
                            .orElseGet(() -> {
                                PowerbankEntity newPb = new PowerbankEntity();
                                newPb.setSerialNumber(sn);
                                newPb.setCabinet(cabinet);
                                newPb.setState(false);
                                return newPb;
                            });
                    powerbank.setState(false);
                    powerbank.setCabinet(cabinet);
                    rentedPowerbanks.add(powerbank);
                }

                // 4. Persistencia transaccional (envuelta en try-catch para capturar Exception)
                RentDTO.RentResponseDTO result;
                try {
                    result = transactionTemplate.execute(status -> {
                        // Crear la renta
                        RentEntity rent = modelMapper.map(rentDTO, RentEntity.class);
                        rent.setState(State.ACTIVE);
                        rent.setUser(user);
                        rent.setCabinet(cabinet);
                        rent.setStartTime(LocalDateTime.now());
                        rent.setExpectedEndTime(LocalDateTime.now().plusHours(rentDTO.getCantHours()));

                        // Configuración de precios
                        PricingConfigEntity pConfig = pricingConfigRepository.findAllByIsActiveTrue().getFirst();
                        rent.setPricingConfig(pConfig);

                        // Promociones
                        List<PromotionEntity> applicablePromotions = promotionServiceImpl.findApplicablePromotions(user, LocalDate.now());
                        PromotionEntity bestPromotion = promotionServiceImpl.selectBestPromotion(applicablePromotions);
                        if (bestPromotion != null) {
                            AppliedPromotionEntity appliedPromotion = new AppliedPromotionEntity(user, bestPromotion, rent, LocalDateTime.now());
                            rent.setAppliedPromotion(appliedPromotion);
                            rent.setPromotionApplied(true);
                            setTotalRentCost(rent, bestPromotion, powerbanksToRent);
                        } else {
                            setTotalRentCost(rent, null, powerbanksToRent);
                        }

                        rent.setPowerbanks(rentedPowerbanks);

                        // Actualizar usuario
                        user.setTotalRentals(user.getTotalRentals() + 1);
                        user.setLastRentalDate(LocalDate.now());
                        user.discountBalance(rent.getTotalCost());
                        user.setUserType();
                        userRepository.save(user);

                        // Actualizar gabinete
                        cabinet.setAvailableSlots(cabinet.getAvailableSlots() - powerbanksToRent);
                        cabinetRepository.save(cabinet);

                        // Guardar powerbanks
                        for (PowerbankEntity pb : rentedPowerbanks) {
                            powerbankRepository.save(pb);
                        }

                        rentRepository.save(rent);
                        if (rent.getAppliedPromotion() != null) {
                            appliedPromotionServiceImpl.saveAppliedPromotion(rent.getAppliedPromotion());
                        }

                        log.info("Rent created successfully - id: {}, user: {}, cost: {}",
                                rent.getId(), user.getUsername(), rent.getTotalCost());
                        return convertToRentResponseDTO(rent);
                    });
                } catch (Exception e) {
                    // Convertir excepción comprobada a RuntimeException para que el Supplier no la lance
                    throw new RuntimeException("Error during transaction: " + e.getMessage(), e);
                }

                return result;

            } catch (Exception e) {
                log.error("Async rent creation failed", e);
                throw new RuntimeException("Error creating rent: " + e.getMessage(), e);
            }
        });
    }

    // ==================== SYNC METHODS (deprecated) ====================

    @Deprecated
    @Override
    public RentDTO.RentResponseDTO saveRent(RentDTO.RentCreateDTO rentDTO, String cabinetId) {
        try {
            return saveRentAsync(rentDTO, cabinetId).get();
        } catch (Exception e) {
            throw new RuntimeException("Error creating rent synchronously", e);
        }
    }

    // ==================== COMPLETE RENT ====================

    @Transactional
    public void completeRent(String returnCabinet, String returnedPowerbankSN) {
        log.info("Rent completion started - returnCabinet: {}, powerbankSN: {}", returnCabinet, returnedPowerbankSN);

        List<RentEntity> rents = rentRepository.findByStateAndPowerbanks_SerialNumber(State.ACTIVE, returnedPowerbankSN);
        if (rents.isEmpty()) {
            throw new ResourceNotFoundException("No active rent found for powerbank: " + returnedPowerbankSN);
        }
        RentEntity rent = rents.getFirst();

        if (!rent.getState().equals(State.ACTIVE)) {
            throw new BusinessRuleViolationException("Rent with id: " + rent.getId() + " is not active");
        }

        LocalDateTime actualEndTime = LocalDateTime.now();
        rent.setEndTime(actualEndTime);

        CabinetEntity cabinet = cabinetRepository.findByImei(returnCabinet)
                .orElseThrow(() -> new ResourceNotFoundException("Cabinet not found"));

        PowerbankEntity powerbank = powerbankRepository.findBySerialNumber(returnedPowerbankSN)
                .orElseThrow(() -> new ResourceNotFoundException("Powerbank not found"));
        if (rent.getPowerbanks().contains(powerbank)) {
            powerbank.setCabinet(cabinet);
            powerbank.setState(true);
            powerbankRepository.save(powerbank);
            cabinet.setAvailableSlots(cabinet.getAvailableSlots() + 1);
            cabinetRepository.save(cabinet);
        }

        float originalCost = rent.getTotalCost();
        float adjustedCost = calculateAdjustedCost(rent, actualEndTime);
        float costDifference = adjustedCost - originalCost;

        UserEntity user = rent.getUser();
        if (costDifference < 0) {
            user.addBalance(Math.abs(costDifference));
            log.info("Early return refund: ${} to user: {}", Math.abs(costDifference), user.getUsername());
        } else if (costDifference > 0) {
            user.discountBalance(costDifference);
            log.info("Late return charge: ${} to user: {}", costDifference, user.getUsername());
        }

        rent.setState(State.COMPLETED);
        rent.setTotalCost(adjustedCost);
        userRepository.save(user);
        rentRepository.save(rent);

        log.info("Rent completed - id: {}, finalCost: {}", rent.getId(), adjustedCost);
    }

    // ==================== UPDATE RENT ====================

    @Override
    @Transactional
    public RentDTO.RentResponseDTO updateRent(RentDTO.RentCreateDTO rentDTO, Long id) {
        RentEntity existingRent = rentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rent not found with ID: " + id));

        existingRent.setExpectedEndTime(existingRent.getStartTime().plusHours(rentDTO.getCantHours()));
        setTotalRentCost(existingRent, null, existingRent.getPowerbanks().size());
        rentRepository.save(existingRent);
        return convertToRentResponseDTO(existingRent);
    }

    // ==================== DELETE RENT ====================

    @Override
    public String deleteRent(Long id) {
        if (!rentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Rent not found with ID: " + id);
        }
        rentRepository.deleteById(id);
        return "Rent deleted";
    }

    // ==================== FIND METHODS ====================

    @Override
    public List<RentDTO.RentResponseDTO> findAllRents() {
        return rentRepository.findAll().stream()
                .map(this::convertToRentResponseDTO)
                .toList();
    }

    @Override
    public List<RentDTO.RentResponseDTO> findAllByOrderByIdAsc() {
        return rentRepository.findAllByOrderByIdAsc().stream()
                .map(this::convertToRentResponseDTO)
                .toList();
    }

    @Override
    public List<RentEntity> findByStateAndPowerbanks_SerialNumber(State state, String serialNumber) {
        return rentRepository.findByStateAndPowerbanks_SerialNumber(state, serialNumber);
    }

    @Override
    public RentDTO.RentResponseDTO findRentById(Long id) {
        RentEntity rent = rentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rent not found with ID: " + id));
        return convertToRentResponseDTO(rent);
    }

    // ==================== AUXILIARY PUBLIC METHODS (not in interface) ====================

    public List<RentDTO.RentResponseDTO> findRentsByRentalPoint(Long rentalPointId) {
        RentalPointEntity rentalPoint = rentalPointRepository.findById(rentalPointId)
                .orElseThrow(() -> new ResourceNotFoundException("RentalPoint not found"));
        List<CabinetEntity> cabinets = rentalPoint.getCabinets();
        List<RentEntity> rents = rentRepository.findByCabinetIn(cabinets);
        return rents.stream().map(this::convertToRentResponseDTO).toList();
    }

    public boolean canSalesmanAccessRentalPoint(String username, Long rentalPointId) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!user.isSalesman()) return false;
        if (user.getAssignedRentalPoint() == null) return false;
        return user.getAssignedRentalPoint().getId().equals(rentalPointId);
    }

    // ==================== PRIVATE HELPERS ====================

    private void setTotalRentCost(RentEntity rent, PromotionEntity bestPromotion, int powerbanksToRent) {
        long rentHours = ChronoUnit.HOURS.between(rent.getStartTime(), rent.getExpectedEndTime());
        if (rentHours < 1) rentHours = 1;

        float totalCost = rent.getPricingConfig().getCostPerHour() * rentHours * powerbanksToRent;

        if (bestPromotion != null) {
            switch (bestPromotion.getType()) {
                case FIRST_RENT_FREE -> totalCost = 0;
                case FREE_MINUTES ->
                        totalCost -= (bestPromotion.getFreeMinutes() / 60f) * rent.getPricingConfig().getCostPerHour();
                case FIXED_DISCOUNT -> totalCost -= bestPromotion.getDiscountValue();
                case PERCENTAGE_DISCOUNT -> totalCost -= bestPromotion.getDiscountValue();
                default -> throw new BusinessRuleViolationException("Invalid promotion type");
            }
        }
        rent.setTotalCost(totalCost);
    }

    private float calculateAdjustedCost(RentEntity rent, LocalDateTime actualEndTime) {
        long actualHours = ChronoUnit.HOURS.between(rent.getStartTime(), actualEndTime);
        if (actualHours < 1) actualHours = 1;
        return actualHours * rent.getPricingConfig().getCostPerHour();
    }

    private RentDTO.RentResponseDTO convertToRentResponseDTO(RentEntity rent) {
        RentDTO.RentResponseDTO dto = modelMapper.map(rent, RentDTO.RentResponseDTO.class);
        if (rent.getPowerbanks() != null) {
            List<PowerbankDTO.PowerbankSummaryDTO> pwbList = rent.getPowerbanks().stream()
                    .map(pw -> modelMapper.map(pw, PowerbankDTO.PowerbankSummaryDTO.class))
                    .toList();
            dto.setPowerbank(pwbList);
        }
        if (rent.getPricingConfig() != null)
            dto.setPricingConfig(modelMapper.map(rent.getPricingConfig(), PricingConfigDTO.PricingConfigResponseDTO.class));
        if (rent.getUser() != null)
            dto.setUser(modelMapper.map(rent.getUser(), UserDTO.UserSummaryDTO.class));
        if (rent.getAppliedPromotion() != null)
            dto.setAppliedPromotion(modelMapper.map(rent.getAppliedPromotion(), AppliedPromotionDTO.AppliedPromotionSummaryDTO.class));
        dto.setPromotionApplied(rent.getPromotionApplied());
        return dto;
    }
}