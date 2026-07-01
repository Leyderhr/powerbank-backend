package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.persistence.entity.RentEntity;
import com.dudu.powerbank.business.persistence.entity.State;
import com.dudu.powerbank.business.presentation.dto.RentDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IRentService {

    RentDTO.RentResponseDTO saveRent(RentDTO.RentCreateDTO rent, String cabinetId);

    RentDTO.RentResponseDTO updateRent(RentDTO.RentCreateDTO rent, Long id);

    List<RentDTO.RentResponseDTO> findAllRents();

    List<RentDTO.RentResponseDTO> findAllByOrderByIdAsc();

    List<RentEntity> findByStateAndPowerbanks_SerialNumber(State state, String serialNumber);

    RentDTO.RentResponseDTO findRentById(Long id);

    String deleteRent(Long id);
}
