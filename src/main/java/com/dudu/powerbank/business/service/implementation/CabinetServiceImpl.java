package com.dudu.powerbank.business.service.implementation;

import cn.hutool.core.util.IdUtil;
import com.dudu.powerbank.business.persistence.entity.CabinetEntity;
import com.dudu.powerbank.business.persistence.repository.ICabinetRepository;
import com.dudu.powerbank.business.presentation.dto.CabinetDTO;
import com.dudu.powerbank.business.service.interfaces.ICabinetService;
import com.dudu.powerbank.protocol.iot.ConnectInfo;
import com.dudu.powerbank.protocol.iot.EMQXApi;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.message.reply.Hole;
import com.dudu.powerbank.protocol.service.RentboxClientService;
import com.dudu.powerbank.protocol.service.mqtt.CheckMqttService;
import com.dudu.powerbank.protocol.vo.MqttVO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CabinetServiceImpl implements ICabinetService {


    @Autowired
    private ICabinetRepository cabinetRepository;

    @Autowired
    private CheckMqttService checkMqttService;

    @Autowired
    private EMQXApi emqxApi;

    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public CabinetDTO.CabinetResponseDTO saveCabinet(CabinetDTO.CabinetCreateDTO cabinetDTO) throws Exception {

        try {
            CabinetEntity savedCabinet = modelMapper.map(cabinetDTO, CabinetEntity.class);
            setHoles(savedCabinet);
            cabinetRepository.save(savedCabinet);
            return modelMapper.map(savedCabinet, CabinetDTO.CabinetResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error saving cabinet: " + e.getMessage());
        }
    }

    @Override
    public CabinetDTO.CabinetResponseDTO updateCabinet(CabinetDTO.CabinetCreateDTO cabinetDTO, Long id) {

        if (!cabinetRepository.existsById(id)) {
            throw new RuntimeException("Cabinet not found with ID: " + id);
        }

        try {
            CabinetEntity savedCabinet = modelMapper.map(cabinetDTO, CabinetEntity.class);
            savedCabinet.setId(id);
            setHoles(savedCabinet);
            cabinetRepository.save(savedCabinet);
            return modelMapper.map(savedCabinet, CabinetDTO.CabinetResponseDTO.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating cabinet: " + e.getMessage());
        }
    }

    @Override
    public String deleteCabinet(Long id) {
        CabinetEntity cabinet = cabinetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cabinet not found with ID: " + id));

        if (cabinet.getPowerbanksList() != null && !cabinet.getPowerbanksList().isEmpty()) {
            throw new IllegalArgumentException("Can't delete this cabinet");
        }

        cabinetRepository.deleteById(id);
        return "Cabinet deleted";
    }

    @Override
    public List<CabinetDTO.CabinetResponseDTO> findAllCabinets() {
        try {
            return cabinetRepository.findAll().stream()
                    .map(c -> modelMapper.map(c, CabinetDTO.CabinetResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all cabinets: " + e.getMessage());
        }

    }

    @Override
    public List<CabinetDTO.CabinetResponseDTO> findAllByOrderByIdAsc() {
        try {
            return cabinetRepository.findAllByOrderByIdAsc().stream()
                    .map(c -> modelMapper.map(c, CabinetDTO.CabinetResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all cabinets: " + e.getMessage());
        }
    }

    @Override
    public CabinetDTO.CabinetResponseDTO findCabinetById(Long id) {
        CabinetEntity cabinet = cabinetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cabinet not found with ID: " + id));

        return modelMapper.map(cabinet, CabinetDTO.CabinetResponseDTO.class);
    }


    private void setHoles(CabinetEntity cabinet) throws Exception {

        try {
            // Send checkAll message to get the list of cabinet's holes
            checkMqttService.sendMessage(cabinet.getImei(), "123", false);
            OnlineStatus online = emqxApi.getOnlineStatus(cabinet.getImei());

            // Wait 3 seconds until the response it's already
            Thread.sleep(3000);

            cabinet.setOnline(online == OnlineStatus.ONLINE);

            // Get & Save the reply
            MqttVO.CheckVO reply = checkMqttService.replyMessage(cabinet.getImei(), "123");

            // Set the total hole of the cabinet
            cabinet.setCantHole(reply.getCheckReply().getHoleList().size());

            int aviableHole = 0;
            for (Hole h : reply.getCheckReply().getHoleList()) {
                if (h.getState() == 1)
                    aviableHole++;
            }

            // Set the number of available holes of the cabinet
            cabinet.setAvailableSlots(aviableHole);

            // Set the state of the cabinet (TRUE:AVAILABLE or FALSE:RENTED/EMPTY)
            cabinet.setState(cabinet.getAvailableSlots() > 0);

        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
