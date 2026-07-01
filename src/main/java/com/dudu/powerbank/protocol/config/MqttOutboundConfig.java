package com.dudu.powerbank.protocol.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;

@Configuration
public class MqttOutboundConfig {

    @Autowired
    private MqttPahoClientFactory mqttClientFactory;

    @Autowired
    private EMQXConfig emqxConfig;

    @Bean
    public MqttPahoMessageHandler mqttOutboundHandler() {
        MqttPahoMessageHandler handler = new MqttPahoMessageHandler(
                emqxConfig.getMqttClientId(),
                mqttClientFactory
        );
        handler.setDefaultQos(1);
        handler.setAsync(true);
        return handler;
    }
}