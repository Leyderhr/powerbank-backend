package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.exception.ResourceNotFoundException;
import com.dudu.powerbank.business.persistence.entity.CabinetEntity;
import com.dudu.powerbank.business.persistence.entity.PowerbankEntity;
import com.dudu.powerbank.business.persistence.repository.ICabinetRepository;
import com.dudu.powerbank.business.persistence.repository.IPowerbankRepository;
import com.dudu.powerbank.business.presentation.dto.PowerbankDTO;
import com.dudu.powerbank.business.service.interfaces.IPowerbankService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PowerbankServiceImpl implements IPowerbankService {

    private final IPowerbankRepository powerbankRepository;
    private final ICabinetRepository cabinetRepository;
    private final ModelMapper modelMapper;

    @Override
    public PowerbankDTO.PowerbankResponseDTO savePowerbank(PowerbankDTO.PowerbankCreateDTO powerbankDTO) {
        PowerbankEntity entity = modelMapper.map(powerbankDTO, PowerbankEntity.class);
        powerbankRepository.save(entity);
        return modelMapper.map(entity, PowerbankDTO.PowerbankResponseDTO.class);
    }

    @Override
    public PowerbankDTO.PowerbankResponseDTO updatePowerBank(PowerbankDTO.PowerbankCreateDTO powerbankDTO, Long id) {
        if (!powerbankRepository.existsById(id)) {
            throw new ResourceNotFoundException("Power bank not found with ID: " + id);
        }
        PowerbankEntity entity = modelMapper.map(powerbankDTO, PowerbankEntity.class);
        entity.setId(id);
        CabinetEntity cabinet = cabinetRepository.findById(powerbankDTO.getCabinetID())
                .orElseThrow(() -> new ResourceNotFoundException("Cabinet not found"));
        entity.setCabinet(cabinet);
        powerbankRepository.save(entity);
        return modelMapper.map(entity, PowerbankDTO.PowerbankResponseDTO.class);
    }

    @Override
    public String deletePowerBank(Long id) {
        PowerbankEntity powerbank = powerbankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Power bank not found with ID: " + id));
        if (powerbank.getRents() != null && !powerbank.getRents().isEmpty()) {
            throw new IllegalArgumentException("Can't delete this powerbank because it has rents");
        }
        powerbankRepository.deleteById(id);
        return "Power bank deleted";
    }

    @Override
    public List<PowerbankDTO.PowerbankResponseDTO> findAllPowerBanks() {
        return powerbankRepository.findAll().stream()
                .map(p -> modelMapper.map(p, PowerbankDTO.PowerbankResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<PowerbankDTO.PowerbankResponseDTO> findAllByOrderByIdAsc() {
        return powerbankRepository.findAllByOrderByIdAsc().stream()
                .map(p -> modelMapper.map(p, PowerbankDTO.PowerbankResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public PowerbankDTO.PowerbankResponseDTO findPowerBankById(Long id) {
        PowerbankEntity powerbank = powerbankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Power bank not found with ID: " + id));
        return modelMapper.map(powerbank, PowerbankDTO.PowerbankResponseDTO.class);
    }

    @Override
    public PowerbankDTO.PowerbankResponseDTO findBySerialNumber(String serialNumber) {
        PowerbankEntity powerbank = powerbankRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Power bank not found with Serial Number: " + serialNumber));
        return modelMapper.map(powerbank, PowerbankDTO.PowerbankResponseDTO.class);
    }
}