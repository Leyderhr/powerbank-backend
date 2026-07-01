package com.dudu.powerbank.protocol.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
@Getter
public class RentboxConfig {
    @Value("${rentbox.config.dRotationRefer}")
    private String dRotationRefer;

    @Value("${rentbox.config.dReturnLocked}")
    private String dReturnLocked;

    @Value("${rentbox.config.dHeadConfig}")
    private String dHeadConfig;

    @Value("${rentbox.config.dRotationNumber}")
    private String dRotationNumber;

    @Value("${rentbox.config.dRotationEnable}")
    private String dRotationEnable;

    @Value("${rentbox.config.dMotorEnable}")
    private String dMotorEnable;

    @Value("${rentbox.config.dAreaConfig}")
    private String dAreaConfig;
}
