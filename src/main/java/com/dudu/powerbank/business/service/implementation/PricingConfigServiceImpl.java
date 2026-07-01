package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.PricingConfigEntity;
import com.dudu.powerbank.business.persistence.repository.IPricingConfigRepository;
import com.dudu.powerbank.business.presentation.dto.PricingConfigDTO;
import com.dudu.powerbank.business.service.interfaces.IPricingConfigService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PricingConfigServiceImpl implements IPricingConfigService {

    @Autowired
    private IPricingConfigRepository pricingConfigRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public PricingConfigDTO.PricingConfigResponseDTO savePricingConfig(PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO) {

        try {
            PricingConfigEntity savedPricingConfig = pricingConfigRepository.save(modelMapper.map(pricingConfigDTO, PricingConfigEntity.class));
            savedPricingConfig.setCreatedAt(LocalDateTime.now());
            return modelMapper.map(savedPricingConfig, PricingConfigDTO.PricingConfigResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error saving pricing config" + e.getMessage());
        }
    }

    @Override
    public PricingConfigDTO.PricingConfigResponseDTO updatePricingConfig(PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO, Long id) {

        if (!pricingConfigRepository.existsById(id)) {
            throw new RuntimeException("Pricing config not found with ID: " + id);
        }

        try {
            PricingConfigEntity savedPricingConfig = modelMapper.map(pricingConfigDTO, PricingConfigEntity.class);
            savedPricingConfig.setId(id);

            pricingConfigRepository.save(savedPricingConfig);
            return modelMapper.map(savedPricingConfig, PricingConfigDTO.PricingConfigResponseDTO.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating pricing config" + e.getMessage());
        }
    }

    @Override
    public String deletePricingConfig(Long id) {

        PricingConfigEntity pricingConfig = pricingConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pricing config not found with ID: " + id));

        pricingConfigRepository.deleteById(id);
        return "Pricing config deleted";
    }

    @Override
    public List<PricingConfigDTO.PricingConfigResponseDTO> findAllPricingConfig() {

        try {
            return pricingConfigRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, PricingConfigDTO.PricingConfigResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all pricing configs: " + e.getMessage());
        }
    }

    @Override
    public List<PricingConfigDTO.PricingConfigResponseDTO> findAllByOrderByIdAsc() {

        try {
            return pricingConfigRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, PricingConfigDTO.PricingConfigResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all pricing configs: " + e.getMessage());
        }
    }

    @Override
    public List<PricingConfigDTO.PricingConfigResponseDTO> findAllByIsActiveTrue() {

        try {
            return pricingConfigRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, PricingConfigDTO.PricingConfigResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all pricing configs: " + e.getMessage());
        }
    }

    @Override
    public PricingConfigDTO.PricingConfigResponseDTO findPricingConfigById(Long id) {

        PricingConfigEntity pricingConfig = pricingConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pricing config not found with ID: " + id));

        return modelMapper.map(pricingConfig, PricingConfigDTO.PricingConfigResponseDTO.class);
    }
}
