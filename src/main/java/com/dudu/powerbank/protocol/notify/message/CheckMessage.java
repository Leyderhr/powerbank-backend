package com.dudu.powerbank.protocol.notify.message;

import com.dudu.powerbank.protocol.iot.message.reply.CheckReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import lombok.Data;

// 仓位弹出
@Data
public class CheckMessage extends CheckReply {
    public CheckMessage(byte[] bytes) throws SerialPortException {
        super(bytes);
    }
}
