package com.dudu.powerbank.protocol.service.mqtt;

import com.dudu.powerbank.protocol.iot.EMQXApi;
import com.dudu.powerbank.protocol.iot.message.SendCommand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LoadAdMqttService {

    @Autowired
    private EMQXApi emqxApi;

    public void sendLoadAdCommand(String clientId) {
        try {
            SendCommand command = SendCommand.loadAd();
            String topic = String.format("/powerbank/%s/user/get", clientId);
            
            emqxApi.sendMessage(clientId, topic, command.getMessage(), 1);
            log.info("Load ad command sent - clientId: {}", clientId);
        } catch (Exception e) {
            log.error("Failed to send load ad command - clientId: {}, error: {}", clientId, e.getMessage(), e);
            throw new RuntimeException("Failed to send load ad command: " + e.getMessage());
        }
    }
}
