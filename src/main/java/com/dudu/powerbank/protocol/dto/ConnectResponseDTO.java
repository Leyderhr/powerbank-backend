package com.dudu.powerbank.protocol.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonPropertyOrder({"code", "type", "data", "msg", "time"})
public class ConnectResponseDTO {

    private int code;
    private int type;
    private String data;
    private String msg;
    private long time;

    public ConnectResponseDTO(int code, int type, String data, String msg, long time) {
        this.code = code;
        this.type = type;
        this.data = data;
        this.msg = msg;
        this.time = time;
    }

}
