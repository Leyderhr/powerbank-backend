package com.dudu.powerbank.protocol.notify.message;

import com.dudu.powerbank.protocol.iot.message.reply.CheckReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

// 整机上报
@Data
public class UploadAllMessage extends CheckReply {
    @Schema(description = "信号值", example = "CSQ:21")
    private String singal;

    @Schema(description = "型号名称", example = "DD-0708S")
    private String model = "DD-0708S";

    public UploadAllMessage(byte[] bytes) throws SerialPortException {
        super(bytes);
    }
}
