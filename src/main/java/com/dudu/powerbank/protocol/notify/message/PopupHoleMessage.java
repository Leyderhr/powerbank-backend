package com.dudu.powerbank.protocol.notify.message;

import com.dudu.powerbank.protocol.iot.message.reply.PopupHoleReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import lombok.Data;

// 仓位弹出
@Data
public class PopupHoleMessage extends PopupHoleReply {
    public PopupHoleMessage(byte[] bytes) throws SerialPortException {
        super(bytes);
    }
}
