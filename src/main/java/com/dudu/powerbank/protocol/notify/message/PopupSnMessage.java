package com.dudu.powerbank.protocol.notify.message;

import com.dudu.powerbank.protocol.iot.message.reply.PopupSnReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import lombok.Data;

// 仓位弹出
@Data
public class PopupSnMessage extends PopupSnReply {
    public PopupSnMessage(byte[] bytes) throws SerialPortException {
        super(bytes);
    }
}
