package com.dudu.powerbank.protocol.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class EMQXConfig {
    @Value("${emqx.productkey}")
    private String productKey;

    @Value("${emqx.authentication}")
    private String authentication;

    @Value("${emqx.mqtt.url}")
    private String mqttUrl;

    @Value("${emqx.mqtt.port}")
    private Integer mqttPort;

    @Value("${emqx.mqtt.username}")
    private String mqttUsername;

    @Value("${emqx.mqtt.password}")
    private String mqttPassword;

    @Value("${emqx.mqtt.client-id}")
    private String mqttClientId;

    @Value("${emqx.api.url}")
    private String apiUrl;

    @Value("${emqx.api.username}")
    private String apiUsername;

    @Value("${emqx.api.password}")
    private String apiPassword;

    @Value("${emqx.topic.get}")
    private String topicGet;

    @Value("${emqx.topic.update}")
    private String topicUpdate;

    @Value("${emqx.topic.heart}")
    private String topicHeart;
}
