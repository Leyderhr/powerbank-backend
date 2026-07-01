package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.presentation.dto.CabinetDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ICabinetService {

    CabinetDTO.CabinetResponseDTO saveCabinet(CabinetDTO.CabinetCreateDTO cabinetDTO) throws Exception;

    CabinetDTO.CabinetResponseDTO updateCabinet(CabinetDTO.CabinetCreateDTO cabinetDTO, Long id);

    String deleteCabinet(Long id);

    List<CabinetDTO.CabinetResponseDTO> findAllCabinets();

    List<CabinetDTO.CabinetResponseDTO> findAllByOrderByIdAsc();

    CabinetDTO.CabinetResponseDTO findCabinetById(Long id);
}
