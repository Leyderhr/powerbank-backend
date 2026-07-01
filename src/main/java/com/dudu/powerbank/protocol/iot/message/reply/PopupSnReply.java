package com.dudu.powerbank.protocol.iot.message.reply;

import cn.hutool.core.util.HexUtil;
import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortData;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortError;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PopupSnReply {
    @Schema(description = "HEX报文", hidden = true)
    private transient byte[] bytes;

    @Schema(description = "机芯板地址", example = "1")
    private int controlIndex;

    @Schema(description = "弹出状态", example = "0")
    private String state;

    @Schema(description = "充电宝SN", example = "10211856")
    private String powerbankSn;

    @Schema(description = "结果,true:成功 false:失败", example = "1")
    private boolean success;

    public PopupSnReply(byte[] bytes) throws SerialPortException {
        this.bytes = bytes;

        SerialPortData data = new SerialPortData(bytes);
        if(data.getCmd() != (byte) 0x31){
            String cmd = "0x" + ProtocolV1Utils.formatPrettyByte(data.getCmd());
            throw new SerialPortException(SerialPortError.CMD, cmd + " is not the right cmd value");
        }

        this.controlIndex = bytes[4] & 0xff;

        String snHexStr = HexUtil.encodeHexStr(new byte[] {bytes[5], bytes[6], bytes[7], bytes[8]});
        this.powerbankSn = Long.valueOf(snHexStr, 16).toString();
        if("0".equals(powerbankSn)){
            this.powerbankSn = "";
        }
        this.state = "0x" + ProtocolV1Utils.formatPrettyByte(bytes[9]);
        this.success = (bytes[9] == (byte) 0x01);
    }
}
