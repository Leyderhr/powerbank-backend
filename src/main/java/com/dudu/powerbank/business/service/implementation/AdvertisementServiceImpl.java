package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.AdvertisementEntity;
import com.dudu.powerbank.business.persistence.repository.IAdvertisementRepository;
import com.dudu.powerbank.business.presentation.dto.AdvertisementDTO;
import com.dudu.powerbank.business.service.interfaces.IAdvertisementService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class AdvertisementServiceImpl implements IAdvertisementService {

    private final IAdvertisementRepository advertisementRepository;
    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public AdvertisementDTO.AdvertisementResponseDTO saveAdvertisement(AdvertisementDTO.AdvertisementCreateDTO dto) {
        log.info("Creating advertisement - title: {}", dto.getTitle());

        AdvertisementEntity entity = modelMapper.map(dto, AdvertisementEntity.class);

        if (entity.getActive() == null) {
            entity.setActive(true);
        }
        if (entity.getScreenBrightness() == null) {
            entity.setScreenBrightness(255);
        }
        if (entity.getWeight() == null) {
            entity.setWeight(0);
        }

        AdvertisementEntity saved = advertisementRepository.save(entity);
        log.info("Advertisement created - id: {}", saved.getId());

        return modelMapper.map(saved, AdvertisementDTO.AdvertisementResponseDTO.class);
    }

    @Override
    public AdvertisementDTO.AdvertisementResponseDTO updateAdvertisement(AdvertisementDTO.AdvertisementCreateDTO dto, Long id) {
        log.info("Updating advertisement - id: {}", id);

        AdvertisementEntity entity = advertisementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Advertisement not found with id: " + id));

        modelMapper.map(dto, entity);
        entity.setId(id);

        AdvertisementEntity updated = advertisementRepository.save(entity);
        log.info("Advertisement updated - id: {}", id);

        return modelMapper.map(updated, AdvertisementDTO.AdvertisementResponseDTO.class);
    }

    @Override
    public String deleteAdvertisement(Long id) {
        log.info("Deleting advertisement - id: {}", id);

        if (!advertisementRepository.existsById(id)) {
            throw new RuntimeException("Advertisement not found with id: " + id);
        }

        advertisementRepository.deleteById(id);
        log.info("Advertisement deleted - id: {}", id);

        return "Advertisement deleted successfully";
    }

    @Override
    public List<AdvertisementDTO.AdvertisementResponseDTO> findAllAdvertisements() {
        return advertisementRepository.findAll().stream()
                .map(entity -> modelMapper.map(entity, AdvertisementDTO.AdvertisementResponseDTO.class))
                .toList();
    }

    @Override
    public List<AdvertisementDTO.AdvertisementResponseDTO> findAllByOrderByWeightDesc() {
        return advertisementRepository.findByActiveTrueOrderByWeightDesc().stream()
                .map(entity -> modelMapper.map(entity, AdvertisementDTO.AdvertisementResponseDTO.class))
                .toList();
    }

    @Override
    public List<AdvertisementDTO.AdvertisementResponseDTO> findAllActiveAdvertisements() {
        return advertisementRepository.findByActiveTrueOrderByWeightDesc().stream()
                .map(entity -> modelMapper.map(entity, AdvertisementDTO.AdvertisementResponseDTO.class))
                .toList();
    }

    @Override
    public AdvertisementDTO.AdvertisementResponseDTO findAdvertisementById(Long id) {
        log.info("Finding advertisement - id: {}", id);

        AdvertisementEntity entity = advertisementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Advertisement not found with id: " + id));

        return modelMapper.map(entity, AdvertisementDTO.AdvertisementResponseDTO.class);
    }
}
