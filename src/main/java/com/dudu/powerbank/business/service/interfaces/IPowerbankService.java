package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.persistence.entity.PowerbankEntity;
import com.dudu.powerbank.business.presentation.dto.PowerbankDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPowerbankService {

    PowerbankDTO.PowerbankResponseDTO savePowerbank(PowerbankDTO.PowerbankCreateDTO powerbankDTO);

    PowerbankDTO.PowerbankResponseDTO updatePowerBank(PowerbankDTO.PowerbankCreateDTO powerbankDTO, Long id);

    String deletePowerBank(Long id);

    List<PowerbankDTO.PowerbankResponseDTO> findAllPowerBanks();

    List<PowerbankDTO.PowerbankResponseDTO> findAllByOrderByIdAsc();

    PowerbankDTO.PowerbankResponseDTO findPowerBankById(Long id);

    PowerbankDTO.PowerbankResponseDTO findBySerialNumber(String serialNumber);
}
