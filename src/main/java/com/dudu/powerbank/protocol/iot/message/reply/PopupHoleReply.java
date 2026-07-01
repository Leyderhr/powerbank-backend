package com.dudu.powerbank.protocol.iot.message.reply;

import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortData;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortError;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class PopupHoleReply {
    @Schema(description = "HEX报文", hidden = true)
    private transient byte[] bytes;

    @Schema(description = "机芯板地址", example = "1")
    private int controlIndex;

    @Schema(description = "仓位地址", example = "1")
    private int holeIndex;

    @Schema(description = "弹出状态", example = "0")
    private String state;

    @Schema(description = "结果,true:成功 false:失败", example = "1")
    private boolean success;

    public PopupHoleReply(byte[] bytes) throws SerialPortException {
        this.bytes = bytes;

        SerialPortData data = new SerialPortData(bytes);

        if(data.getCmd() != (byte) 0x21){
            String cmd = "0x" + ProtocolV1Utils.formatPrettyByte(data.getCmd());
            throw new SerialPortException(SerialPortError.CMD, cmd);
        }

        this.controlIndex = bytes[4] & 0xff;
        this.holeIndex = bytes[5] & 0xff;
        this.state = "0x" + ProtocolV1Utils.formatPrettyByte(bytes[6]);
        this.success = (bytes[6] == (byte) 0x01);
    }
}
