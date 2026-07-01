package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.*;
import com.dudu.powerbank.business.persistence.repository.ICabinetRepository;
import com.dudu.powerbank.business.persistence.repository.IRentalPointRepository;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import com.dudu.powerbank.business.presentation.dto.RentalPointDTO;
import com.dudu.powerbank.business.service.interfaces.IRentalPointService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RentalPointServiceImpl implements IRentalPointService {

    private final IRentalPointRepository rentalPointRepository;
    private final IUserRepository userRepository;
    private final ICabinetRepository cabinetRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    @Transactional
    public RentalPointDTO.RentalPointResponseDTO saveRentalPoint(RentalPointDTO.RentalPointCreateDTO rentalPointDTO) {
        RentalPointEntity rentalPoint = modelMapper.map(rentalPointDTO, RentalPointEntity.class);
        RentalPointEntity savedRentalPoint = rentalPointRepository.save(rentalPoint);
        return convertToRentalPointResponseDTO(savedRentalPoint);
    }

    @Override
    @Transactional
    public RentalPointDTO.RentalPointResponseDTO updateRentalPoint(RentalPointDTO.RentalPointCreateDTO rentalPointDTO, Long id) {
        RentalPointEntity rentalPoint = rentalPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("RentalPoint not found with id: " + id));

        modelMapper.map(rentalPointDTO, rentalPoint);
        rentalPoint.setId(id);

        RentalPointEntity updatedRentalPoint = rentalPointRepository.save(rentalPoint);
        return convertToRentalPointResponseDTO(updatedRentalPoint);
    }

    @Override
    @Transactional
    public String deleteRentalPoint(Long id) {
        if (!rentalPointRepository.existsById(id)) {
            throw new RuntimeException("RentalPoint not found with id: " + id);
        }

        // Verificar que no tenga gabinetes o salesmen asignados
        RentalPointEntity rentalPoint = rentalPointRepository.findById(id).get();
        if (!rentalPoint.getCabinets().isEmpty()) {
            throw new RuntimeException("Cannot delete rental point with assigned cabinets");
        }
        if (!rentalPoint.getSalesmen().isEmpty()) {
            throw new RuntimeException("Cannot delete rental point with assigned salesmen");
        }

        rentalPointRepository.deleteById(id);
        return "RentalPoint deleted successfully";
    }

    @Override
    public List<RentalPointDTO.RentalPointResponseDTO> findAllRentalPoints() {
        return rentalPointRepository.findAll().stream()
                .map(this::convertToRentalPointResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<RentalPointDTO.RentalPointSummaryDTO> findAllByOrderByIdAsc() {
        return rentalPointRepository.findAllByOrderByIdAsc().stream()
                .map(this::convertToRentalPointSummaryDTO)
                .collect(Collectors.toList());
    }

    @Override
    public RentalPointDTO.RentalPointResponseDTO findRentalPointById(Long id) {
        RentalPointEntity rentalPoint = rentalPointRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("RentalPoint not found with id: " + id));
        return convertToRentalPointResponseDTO(rentalPoint);
    }

    @Override
    @Transactional
    public RentalPointDTO.RentalPointResponseDTO assignSalesmanToRentalPoint(Long rentalPointId, Long salesmanId) {
        RentalPointEntity rentalPoint = rentalPointRepository.findById(rentalPointId)
                .orElseThrow(() -> new RuntimeException("RentalPoint not found"));

        UserEntity salesman = userRepository.findById(salesmanId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verificar que el usuario sea SALESMAN
        if (!salesman.isSalesman()) {
            throw new RuntimeException("User is not a salesman");
        }

        // Asignar el punto de venta al salesman
        salesman.setAssignedRentalPoint(rentalPoint);
        userRepository.save(salesman);

        return convertToRentalPointResponseDTO(rentalPoint);
    }

    @Override
    @Transactional
    public RentalPointDTO.RentalPointResponseDTO assignCabinetToRentalPoint(Long rentalPointId, Long cabinetId) {
        RentalPointEntity rentalPoint = rentalPointRepository.findById(rentalPointId)
                .orElseThrow(() -> new RuntimeException("RentalPoint not found"));

        CabinetEntity cabinet = cabinetRepository.findById(cabinetId)
                .orElseThrow(() -> new RuntimeException("Cabinet not found"));

        // Asignar el punto de venta al gabinete
        cabinet.setRentalPoint(rentalPoint);
        cabinetRepository.save(cabinet);

        return convertToRentalPointResponseDTO(rentalPoint);
    }

    @Override
    public List<RentalPointDTO.RentalPointSummaryDTO> getAvailableRentalPoints() {
        return rentalPointRepository.findAll().stream()
                .filter(RentalPointEntity::isOpen)
                .map(this::convertToRentalPointSummaryDTO)
                .collect(Collectors.toList());
    }

    private RentalPointDTO.RentalPointResponseDTO convertToRentalPointResponseDTO(RentalPointEntity rentalPoint) {
        RentalPointDTO.RentalPointResponseDTO dto = modelMapper.map(rentalPoint, RentalPointDTO.RentalPointResponseDTO.class);
        dto.setOpen(rentalPoint.isOpen());
        return dto;
    }

    private RentalPointDTO.RentalPointSummaryDTO convertToRentalPointSummaryDTO(RentalPointEntity rentalPoint) {
        RentalPointDTO.RentalPointSummaryDTO dto = modelMapper.map(rentalPoint, RentalPointDTO.RentalPointSummaryDTO.class);
        dto.setOpen(rentalPoint.isOpen());
        dto.setTotalCabinets(rentalPoint.getCabinets() != null ? rentalPoint.getCabinets().size() : 0);
        dto.setTotalSalesmen(rentalPoint.getSalesmen() != null ? rentalPoint.getSalesmen().size() : 0);
        return dto;
    }
}