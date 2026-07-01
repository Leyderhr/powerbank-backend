package com.dudu.powerbank.protocol.config;

import lombok.Data;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@ConfigurationProperties(prefix = "")
@Data
public class NotifyConfig {
    @Data
    public static class Notify {
        private String url;
        private Long timeout;
        private Boolean enabled;
    }

    private List<Notify> notifyList;

    public List<Notify> getEnabledNotifyList(){
        List data = notifyList.stream().filter(item -> item.enabled).collect(Collectors.toList());
        return data;
    }
}
