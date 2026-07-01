package com.dudu.powerbank.protocol.iot.message.reply;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class Control {
    @Schema(description = "机芯板地址", example = "1")
    private int controlIndex;

    @Schema(description = "预留1", hidden = true)
    private int undefined1;

    @Schema(description = "预留2", hidden = true)
    private int undefined2;

    @Schema(description = "温度", example = "16")
    private int temp;

    @Schema(description = "软件版本号", example = "12")
    private int softVersion;

    @Schema(description = "硬件版本号", example = "13")
    private int hardVersion;

    @Schema(description = "HEX报文", hidden = true)
    private transient byte[] bytes;

    public Control(byte[] bytes) {
        this.bytes = bytes;
        this.controlIndex = bytes[0] & 0XFF;
        this.undefined1 = bytes[1] & 0XFF;
        this.undefined2 = bytes[2] & 0XFF;
        this.temp = bytes[3] & 0XFF;
        this.softVersion = bytes[4] & 0XFF;
        this.hardVersion = bytes[5] & 0XFF;
    }
}
