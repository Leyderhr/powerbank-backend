package com.dudu.powerbank.protocol.vo;


import cn.hutool.json.JSONObject;
import lombok.Data;

@Data
public class ResEmqxMessageVO<T> {
    private String messageId;
    private String clientId;
    private String messageType;
    private Long uploadTime;
    private Long notifyTime;

    private JSONObject data; // 泛型类型的 data

    // Getters and Setters
}
