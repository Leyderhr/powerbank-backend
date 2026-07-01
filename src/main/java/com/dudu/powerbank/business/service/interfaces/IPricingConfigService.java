package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.presentation.dto.PricingConfigDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPricingConfigService {

    PricingConfigDTO.PricingConfigResponseDTO savePricingConfig(PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO);

    PricingConfigDTO.PricingConfigResponseDTO updatePricingConfig(PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO, Long id);

    String deletePricingConfig(Long id);

    List<PricingConfigDTO.PricingConfigResponseDTO> findAllPricingConfig();

    List<PricingConfigDTO.PricingConfigResponseDTO> findAllByOrderByIdAsc();

    List<PricingConfigDTO.PricingConfigResponseDTO> findAllByIsActiveTrue();

    PricingConfigDTO.PricingConfigResponseDTO findPricingConfigById(Long id);
}
