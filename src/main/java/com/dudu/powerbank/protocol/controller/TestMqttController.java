package com.dudu.powerbank.protocol.controller;

import com.dudu.powerbank.protocol.service.mqtt.MqttService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestMqttController {

    @Autowired
    private MqttService mqttService;

    @GetMapping("/test/mqtt")
    public String testMqtt(@RequestParam String message, @RequestParam String topic) {
        try {
            mqttService.sendToMqtt(topic, message);

            return "Mensaje enviado al topic: " + topic;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}