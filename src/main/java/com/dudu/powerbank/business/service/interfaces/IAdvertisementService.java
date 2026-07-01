package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.presentation.dto.AdvertisementDTO;

import java.util.List;

public interface IAdvertisementService {

    AdvertisementDTO.AdvertisementResponseDTO saveAdvertisement(AdvertisementDTO.AdvertisementCreateDTO dto);
    AdvertisementDTO.AdvertisementResponseDTO updateAdvertisement(AdvertisementDTO.AdvertisementCreateDTO dto, Long id);
    String deleteAdvertisement(Long id);
    List<AdvertisementDTO.AdvertisementResponseDTO> findAllAdvertisements();
    List<AdvertisementDTO.AdvertisementResponseDTO> findAllByOrderByWeightDesc();
    List<AdvertisementDTO.AdvertisementResponseDTO> findAllActiveAdvertisements();
    AdvertisementDTO.AdvertisementResponseDTO findAdvertisementById(Long id);
}
