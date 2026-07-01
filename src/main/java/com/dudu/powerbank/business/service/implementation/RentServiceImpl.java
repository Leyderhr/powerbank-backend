package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.*;
import com.dudu.powerbank.business.persistence.repository.*;
import com.dudu.powerbank.business.presentation.dto.*;
import com.dudu.powerbank.business.service.interfaces.IRentService;
import com.dudu.powerbank.protocol.iot.message.reply.Hole;
import com.dudu.powerbank.protocol.service.mqtt.CheckMqttService;
import com.dudu.powerbank.protocol.service.mqtt.PupupSnMqttService;
import com.dudu.powerbank.protocol.vo.MqttVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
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
    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public RentDTO.RentResponseDTO saveRent(RentDTO.RentCreateDTO rentDTO, String cabinetId) {
        log.info("Rent creation started - cabinetId: {}, requestedPowerbanks: {}, requestedHours: {}", 
            cabinetId, rentDTO.getCantPowerbank(), rentDTO.getCantHours());
        
        try {
            int cantPowerbank = rentDTO.getCantPowerbank();

            // Set the User and Cabinet
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            log.debug("Rent creation - authenticatedUser: {}", username);

            UserEntity user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            log.debug("Rent creation - user found: {}, balance: {}", user.getUsername(), user.getAccountBalance());

            CabinetEntity cabinet = cabinetRepository.findByImei(cabinetId)
                    .orElseThrow(() -> new RuntimeException("Cabinet not found"));
            log.debug("Rent creation - cabinet found: {}, availableSlots: {}", cabinet.getImei(), cabinet.getAvailableSlots());

            // MQTT Cabinet Check
            log.debug("Rent creation - sending MQTT check command to cabinet: {}", cabinet.getImei());
            checkMqttService.sendMessage(cabinet.getImei(), "123", true);

            // Wait 3 seconds until the response it's already
            Thread.sleep(5000);

            // Get & Save the reply
            MqttVO.CheckVO reply = checkMqttService.replyMessage(cabinet.getImei(), "123");
            log.debug("Rent creation - MQTT check response received for cabinet: {}", cabinet.getImei());

            List<Hole> aviableHoles = reply.getCheckReply().getHoleList().stream()
                    .filter(hole -> hole.getPowerbankSn() != null && !hole.getPowerbankSn().isEmpty())
                    .toList();

            int powerbanksToRent = Math.min(cantPowerbank, aviableHoles.size());
            log.debug("Rent creation - available powerbanks: {}, requested: {}, toRent: {}", 
                aviableHoles.size(), cantPowerbank, powerbanksToRent);

            if (powerbanksToRent == 0) {
                log.warn("Rent creation failed - cabinet has no available powerbanks: {}", cabinet.getImei());
                throw new RuntimeException("Cabinet has no power bank");
            }

            // Create the Rent
            RentEntity savedRent = modelMapper.map(rentDTO, RentEntity.class);
            savedRent.setState(State.ACTIVE);
            savedRent.setUser(user);
            savedRent.setCabinet(cabinet);
            savedRent.setExpectedEndTime(LocalDateTime.now().plusHours(rentDTO.getCantHours()));

            // Searching and setting the active pricing config
            PricingConfigEntity pConfig = pricingConfigRepository.findAllByIsActiveTrue().getFirst();
            savedRent.setPricingConfig(pConfig);

            // Searching applicable promotions
            List<PromotionEntity> applicablePromotions = promotionServiceImpl.findApplicablePromotions(user, LocalDate.now());
            PromotionEntity bestPromotion = promotionServiceImpl.selectBestPromotion(applicablePromotions);
            log.debug("Rent creation - applicable promotions: {}, bestPromotion: {}", 
                applicablePromotions.size(), bestPromotion != null ? bestPromotion.getName() : "none");

            // Validate start and end rent dates
            validateRentDate(savedRent);

            // Set Promotions and Cost
            if (bestPromotion != null) {
                log.info("Rent creation - applying promotion: {} to user: {}", bestPromotion.getName(), user.getUsername());
                AppliedPromotionEntity appliedPromotion = new AppliedPromotionEntity(user, bestPromotion, savedRent, LocalDateTime.now());

                savedRent.setAppliedPromotion(appliedPromotion);
                savedRent.setPromotionApplied(true);

                // Calculate the total rental cost with promotion
                setTotalRentCost(savedRent, bestPromotion, powerbanksToRent);
            } else {
                log.debug("Rent creation - no promotions applied for user: {}", user.getUsername());
                // Calculate the total rental cost without promotion
                setTotalRentCost(savedRent, null, powerbanksToRent);
            }
            log.debug("Rent creation - total cost calculated: ${}", savedRent.getTotalCost());

            List<PowerbankEntity> rentedPowerbanks = new ArrayList<>();
            log.debug("Rent creation - starting powerbank popup process for {} powerbanks", powerbanksToRent);

            for (int i = 0; i < powerbanksToRent; i++) {
                String sn = aviableHoles.get(i).getPowerbankSn();
                log.debug("Rent creation - processing powerbank {}/{}: {}", i+1, powerbanksToRent, sn);

                pupupSnMqttService.sendMessage(cabinet.getImei(), "123", sn);

                PowerbankEntity powerbank = powerbankRepository.findBySerialNumber(sn);
                // Creamos el powerbank si no está en el sistema.
                if (powerbank == null) {
                    log.info("Rent creation - creating new powerbank in system: {}", sn);
                    powerbank = new PowerbankEntity();
                    powerbank.setSerialNumber(sn);
                    powerbank.setCabinet(cabinet);
                    powerbank.setState(false);
                    powerbank = powerbankRepository.save(powerbank);
                } else {
                    log.debug("Rent creation - updating existing powerbank state: {}", sn);
                    powerbank.setState(false);
                    powerbankRepository.save(powerbank);
                }
                rentedPowerbanks.add(powerbank);
                cabinet.setAvailableSlots(cabinet.getAvailableSlots() - 1);
                cabinetRepository.save(cabinet);

                // Wait 3 seconds until the response it's already
                Thread.sleep(5000);
            }
            savedRent.setPowerbanks(rentedPowerbanks);


            // Update the user
            float previousBalance = user.getAccountBalance();
            user.setTotalRentals(user.getTotalRentals() + 1);
            user.setLastRentalDate(LocalDate.now()); // Solo la fecha, sin hora
            user.discountBalance(savedRent.getTotalCost());
            user.setUserType();
            userRepository.save(user);
            log.info("Rent creation - user balance updated: {} -> {}, totalRentals: {}", 
                previousBalance, user.getAccountBalance(), user.getTotalRentals());

            rentRepository.save(savedRent);

            if (savedRent.getAppliedPromotion() != null) {
                appliedPromotionServiceImpl.saveAppliedPromotion(savedRent.getAppliedPromotion());
            }

            log.info("Rent created successfully - id: {}, user: {}, cabinet: {}, powerbanks: {}, cost: ${}", 
                savedRent.getId(), user.getUsername(), cabinet.getImei(), powerbanksToRent, savedRent.getTotalCost());
            
            return convertToRentResponseDTO(savedRent);
        } catch (Exception e) {
            log.error("Rent creation failed - cabinetId: {}, error: {}", cabinetId, e.getMessage(), e);
            throw new RuntimeException("Error saving rent: " + e.getMessage());
        }

    }


    public void completeRent(String returnCabinet, String returnedPowerbankSN) {
        log.info("Rent completion started - returnCabinet: {}, powerbankSN: {}", returnCabinet, returnedPowerbankSN);
        
        try {
            List<RentEntity> rents = findByStateAndPowerbanks_SerialNumber(State.ACTIVE, returnedPowerbankSN);
            if (rents.isEmpty()) {
                log.warn("Rent completion failed - no active rent found for powerbank: {}", returnedPowerbankSN);
                throw new RuntimeException("No active rent found for powerbank: " + returnedPowerbankSN);
            }
            
            RentEntity rent = rents.getFirst();
            log.debug("Rent completion - found active rent: {}, user: {}", rent.getId(), rent.getUser().getUsername());

            if (!rent.getState().equals(State.ACTIVE)) {
                log.warn("Rent completion failed - rent {} is not active, current state: {}", rent.getId(), rent.getState());
                throw new RuntimeException("Rent with id:" + rent.getId() + " is not active");
            }

            LocalDateTime actualEndTime = LocalDateTime.now();
            rent.setEndTime(actualEndTime);
            log.debug("Rent completion - actual end time set: {}", actualEndTime);

            CabinetEntity cabinet = cabinetRepository.findByImei(returnCabinet)
                    .orElseThrow(() -> new RuntimeException("Cabinet not found"));
            log.debug("Rent completion - return cabinet found: {}", cabinet.getImei());

            PowerbankEntity powerbank = powerbankRepository.findBySerialNumber(returnedPowerbankSN);
            if (powerbank != null && rent.getPowerbanks().contains(powerbank)) {
                log.debug("Rent completion - updating powerbank location: {} -> {}", 
                    powerbank.getCabinet().getImei(), cabinet.getImei());
                // Actualizar ubicación del powerbank
                powerbank.setCabinet(cabinet);
                powerbank.setState(true);
                powerbankRepository.save(powerbank);

                cabinet.setAvailableSlots(cabinet.getAvailableSlots() + 1);
                cabinetRepository.save(cabinet);
            }

            // 4. Calcular ajuste de costo
            float originalCost = rent.getTotalCost();
            float adjustedCost = calculateAdjustedCost(rent, actualEndTime);
            float costDifference = adjustedCost - originalCost;
            log.debug("Rent completion - cost calculation: original=${}, adjusted=${}, difference=${}", 
                originalCost, adjustedCost, costDifference);

            // 5. Ajustar saldo del usuario
            UserEntity user = rent.getUser();
            float previousBalance = user.getAccountBalance();
            if (costDifference < 0) {
                // Reembolso (devolución temprana)
                user.addBalance(Math.abs(costDifference));
                log.info("Rent completion - early return refund: ${} to user: {}", Math.abs(costDifference), user.getUsername());
            } else if (costDifference > 0) {
                // Cargo adicional (devolución tardía)
                user.discountBalance(costDifference);
                log.info("Rent completion - late return charge: ${} to user: {}", costDifference, user.getUsername());
            }

            // 6. Actualizar renta
            rent.setState(State.COMPLETED);
            rent.setTotalCost(adjustedCost);

            userRepository.save(user);
            rentRepository.save(rent);
            
            log.info("Rent completed successfully - id: {}, user: {}, powerbank: {}, finalCost: ${}, userBalance: {} -> {}", 
                rent.getId(), user.getUsername(), returnedPowerbankSN, adjustedCost, previousBalance, user.getAccountBalance());
                
        } catch (Exception e) {
            log.error("Rent completion failed - returnCabinet: {}, powerbankSN: {}, error: {}", 
                returnCabinet, returnedPowerbankSN, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public RentDTO.RentResponseDTO updateRent(RentDTO.RentCreateDTO rentDTO, Long id) {
        // Verificar que existe
        if (!rentRepository.existsById(id)) {
            throw new RuntimeException("Rent not found with ID: " + id);
        }

        try {
            RentEntity updatedRent = modelMapper.map(rentDTO, RentEntity.class);
            updatedRent.setId(id);
            rentRepository.save(updatedRent);
            return modelMapper.map(updatedRent, RentDTO.RentResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error updating rent: " + e.getMessage());
        }

    }

    @Override
    public String deleteRent(Long id) {
        if (!rentRepository.existsById(id)) {
            throw new RuntimeException("Rent not found with ID: " + id);
        }

        rentRepository.deleteById(id);
        return "Rent deleted";
    }

    @Override
    public List<RentDTO.RentResponseDTO> findAllRents() {
        try {
            return rentRepository.findAll()
                    .stream()
                    .map(this::convertToRentResponseDTO)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all rents: " + e.getMessage());
        }
    }

    @Override
    public List<RentDTO.RentResponseDTO> findAllByOrderByIdAsc() {
        try {
            return rentRepository.findAllByOrderByIdAsc()
                    .stream()
                    .map(this::convertToRentResponseDTO)
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all rents: " + e.getMessage());
        }
    }

    @Override
    public List<RentEntity> findByStateAndPowerbanks_SerialNumber(State state, String serialNumber) {
        try {
            return rentRepository.findByStateAndPowerbanks_SerialNumber(state, serialNumber)
                    .stream()
                    .map(entity -> modelMapper.map(entity, RentEntity.class))
                    .toList();
        } catch (Exception e) {
            throw new RuntimeException("Error finding all rents: " + e.getMessage());
        }
    }

    @Override
    public RentDTO.RentResponseDTO findRentById(Long id) {
        RentEntity rent = rentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rent not found with ID: " + id));

        return convertToRentResponseDTO(rent);
    }

    public List<RentDTO.RentResponseDTO> findRentsByRentalPoint(Long rentalPointId) {
        RentalPointEntity rentalPoint = rentalPointRepository.findById(rentalPointId)
                .orElseThrow(() -> new RuntimeException("RentalPoint not found"));

        // Obtener todos los gabinetes del punto de venta
        List<CabinetEntity> cabinets = rentalPoint.getCabinets();

        // Obtener todas las rentas de esos gabinetes
        List<RentEntity> rents = rentRepository.findByCabinetIn(cabinets);

        return rents.stream()
                .map(this::convertToRentResponseDTO)
                .toList();
    }

    public boolean canSalesmanAccessRentalPoint(String username, Long rentalPointId) {

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isSalesman()) {
            return false;
        }

        // Si el salesman no tiene punto asignado, no puede acceder a ninguno
        if (user.getAssignedRentalPoint() == null) {
            return false;
        }

        // Verificar si el punto solicitado es el asignado al salesman
        return user.getAssignedRentalPoint().getId().equals(rentalPointId);
    }


    // Auxiliaries methods for create a rent
    // -----------------------------------------------------------------------------------------------------------------
    private void validateRentDate(RentEntity rent) {

        if (rent.getExpectedEndTime() != null) {
            if (rent.getExpectedEndTime().isBefore(rent.getStartTime()) || rent.getExpectedEndTime().equals(rent.getStartTime())) {
                throw new IllegalArgumentException("Expected end time must be in the future");
            }
        }

        if (rent.getEndTime() != null) {
            if (rent.getEndTime().isBefore(rent.getStartTime()) ||
                    rent.getEndTime().equals(rent.getStartTime())) {
                throw new IllegalArgumentException("End time must be in the future");
            }
        }
    }


    private void setTotalRentCost(RentEntity rent, PromotionEntity bestPromotion, int powerbanksToRent) {

        long rentHours = rent.getExpectedEndTime().getHour() - rent.getStartTime().getHour();
        float totalCost = rent.getPricingConfig().getCostPerHour() * rentHours * powerbanksToRent;

        if (rentHours < 1) {
            throw new IllegalArgumentException("RentHours must be at least one");
        }
        if (bestPromotion != null) {
            switch (bestPromotion.getType()) {

                // The first rent of the user is free
                case FIRST_RENT_FREE -> totalCost = 0;

                // The first 15 minutes of the rents are free
                case FREE_MINUTES ->
                        totalCost -= (bestPromotion.getFreeMinutes() / 60f) * rent.getPricingConfig().getCostPerHour();

                // The balance account of the
                case FIXED_DISCOUNT -> totalCost -= bestPromotion.getDiscountValue();

                case PERCENTAGE_DISCOUNT -> totalCost -= bestPromotion.getDiscountValue();

                default -> throw new RuntimeException("Invalid promotion type");

            }
        }
        rent.setTotalCost(totalCost);
    }


    private float calculateAdjustedCost(RentEntity rent, LocalDateTime actualEndTime) {
        // Calcular horas reales
        long actualHours = ChronoUnit.HOURS.between(
                rent.getStartTime(),
                actualEndTime
        );

        float hourlyRate = rent.getPricingConfig().getCostPerHour();
        return actualHours * hourlyRate;
    }
    // -----------------------------------------------------------------------------------------------------------------

    private RentDTO.RentResponseDTO convertToRentResponseDTO(RentEntity rent) {
        RentDTO.RentResponseDTO dto = modelMapper.map(rent, RentDTO.RentResponseDTO.class);

        // Mapear powerbanks
        List<PowerbankDTO.PowerbankSummaryDTO> pwbDTO = new ArrayList<>();
        if (rent.getPowerbanks() != null) {
            for (PowerbankEntity pw : rent.getPowerbanks()) {
                PowerbankDTO.PowerbankSummaryDTO powerbankDto = modelMapper.map(pw, PowerbankDTO.PowerbankSummaryDTO.class);
                pwbDTO.add(powerbankDto);
            }
        }
        dto.setPowerbank(pwbDTO);

        // Mapear otros campos si es necesario
        if (rent.getPricingConfig() != null) {
            dto.setPricingConfig(modelMapper.map(rent.getPricingConfig(), PricingConfigDTO.PricingConfigResponseDTO.class));
        }

        if (rent.getUser() != null) {
            dto.setUser(modelMapper.map(rent.getUser(), UserDTO.UserSummaryDTO.class));
        }

        if (rent.getAppliedPromotion() != null) {
            dto.setAppliedPromotion(modelMapper.map(rent.getAppliedPromotion(), AppliedPromotionDTO.AppliedPromotionSummaryDTO.class));
        }

        dto.setPromotionApplied(rent.getPromotionApplied());

        return dto;
    }


}
