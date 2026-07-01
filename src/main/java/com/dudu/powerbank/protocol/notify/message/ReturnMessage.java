package com.dudu.powerbank.protocol.notify.message;

import com.dudu.powerbank.protocol.iot.message.reply.ReturnReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import lombok.Data;

// 充电宝归还 Devolución del power bank
@Data
public class ReturnMessage extends ReturnReply {
    public ReturnMessage(byte[] bytes) throws SerialPortException {
        super(bytes);
    }
}
