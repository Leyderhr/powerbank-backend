package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.presentation.dto.RentalPointDTO;

import java.util.List;

public interface IRentalPointService {

    RentalPointDTO.RentalPointResponseDTO saveRentalPoint(RentalPointDTO.RentalPointCreateDTO rentalPointDTO);

    RentalPointDTO.RentalPointResponseDTO updateRentalPoint(RentalPointDTO.RentalPointCreateDTO rentalPointDTO, Long id);

    String deleteRentalPoint(Long id);

    List<RentalPointDTO.RentalPointResponseDTO> findAllRentalPoints();

    List<RentalPointDTO.RentalPointSummaryDTO> findAllByOrderByIdAsc();

    RentalPointDTO.RentalPointResponseDTO findRentalPointById(Long id);

    RentalPointDTO.RentalPointResponseDTO assignSalesmanToRentalPoint(Long rentalPointId, Long salesmanId);

    RentalPointDTO.RentalPointResponseDTO assignCabinetToRentalPoint(Long rentalPointId, Long cabinetId);

    List<RentalPointDTO.RentalPointSummaryDTO> getAvailableRentalPoints();
}