package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.CabinetEntity;
import com.dudu.powerbank.business.persistence.entity.PowerbankEntity;
import com.dudu.powerbank.business.persistence.repository.ICabinetRepository;
import com.dudu.powerbank.business.persistence.repository.IPowerbankRepository;
import com.dudu.powerbank.business.presentation.dto.PowerbankDTO;
import com.dudu.powerbank.business.service.interfaces.IPowerbankService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PowerbankServiceImpl implements IPowerbankService {

    @Autowired
    private IPowerbankRepository powerbankRepository;

    @Autowired
    private ICabinetRepository cabinetRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public PowerbankDTO.PowerbankResponseDTO savePowerbank(PowerbankDTO.PowerbankCreateDTO powerbankDTO) {

        try{
            PowerbankEntity savedPowerbank = powerbankRepository.save(modelMapper.map(powerbankDTO, PowerbankEntity.class));
            return modelMapper.map(savedPowerbank, PowerbankDTO.PowerbankResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error saving power bank" + e.getMessage());
        }
    }

    @Override
    public PowerbankDTO.PowerbankResponseDTO updatePowerBank(PowerbankDTO.PowerbankCreateDTO powerbankDTO, Long id) {

        if(!powerbankRepository.existsById(id)){
            throw new RuntimeException("Power bank not found with ID: " + id);
        }

        try {
            PowerbankEntity savedPowerBank = modelMapper.map(powerbankDTO, PowerbankEntity.class);
            savedPowerBank.setId(id);

            CabinetEntity cabinet = cabinetRepository.findById(powerbankDTO.getCabinetID()).
                    orElseThrow(() -> new RuntimeException("Cabinet not found"));

            savedPowerBank.setCabinet(cabinet);
            powerbankRepository.save(savedPowerBank);
            return modelMapper.map(savedPowerBank, PowerbankDTO.PowerbankResponseDTO.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating powerbank: " + e.getMessage());
        }
    }

    @Override
    public String deletePowerBank(Long id) {
        PowerbankEntity powerbank = powerbankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Power bank not found with ID: " + id));

        if (powerbank.getRents() != null && !powerbank.getRents().isEmpty()) {
            throw new IllegalArgumentException("Can't delete this powerbank");
        }
        powerbankRepository.deleteById(id);
        return "Power bank deleted";
    }

    @Override
    public List<PowerbankDTO.PowerbankResponseDTO> findAllPowerBanks() {
        try {
            return powerbankRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, PowerbankDTO.PowerbankResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all powerbanks: " + e.getMessage());
        }
    }

    @Override
    public List<PowerbankDTO.PowerbankResponseDTO> findAllByOrderByIdAsc() {
        try {
            return powerbankRepository.findAllByOrderByIdAsc().stream()
                    .map(p -> modelMapper.map(p, PowerbankDTO.PowerbankResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all powerbanks: " + e.getMessage());
        }
    }

    @Override
    public PowerbankDTO.PowerbankResponseDTO findPowerBankById(Long id) {
        PowerbankEntity powerbank = powerbankRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Power bank not found with ID: " + id));

        return modelMapper.map(powerbank, PowerbankDTO.PowerbankResponseDTO.class);
    }

    @Override
    public PowerbankDTO.PowerbankResponseDTO findBySerialNumber(String serialNumber) {
        try {
            PowerbankEntity powerbank = powerbankRepository.findBySerialNumber(serialNumber);

            return modelMapper.map(powerbank, PowerbankDTO.PowerbankResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Power bank not found with Serial Number: " + serialNumber + e.getMessage());
        }
    }


}
