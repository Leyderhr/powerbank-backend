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
public class ReturnReply {
    @Schema(description = "HEX报文", hidden = true)
    private transient byte[] bytes;

    @Schema(description = "机芯板地址", example = "1")
    private int controlIndex;

    @Schema(description = "仓位地址", example = "1")
    private int holeIndex;

    @Schema(description = "区域码", example = "7")
    private int area;

    @Schema(description = "充电宝SN", example = "10211856")
    private String powerbankSn;

    @Schema(description = "归还状态", example = "0")
    private String state;

    @Schema(description = "软件版本", example = "12")
    private int softVersion;

    @Schema(description = "电量", example = "10")
    private int soc;

    @Schema(description = "结果,true:成功 false:失败", example = "1")
    private boolean success;

    public ReturnReply(byte[] bytes) throws SerialPortException {
        this.bytes = bytes;

        SerialPortData data = new SerialPortData(bytes);

        if(data.getCmd() != (byte) 0x40){
            String cmd = "0x" + ProtocolV1Utils.formatPrettyByte(data.getCmd());
            throw new SerialPortException(SerialPortError.CMD, cmd);
        }

        this.controlIndex = bytes[4] & 0xff;
        this.holeIndex = bytes[5] & 0xff;
        this.area = bytes[6] & 0xff;

        // 充电宝SN
        String snHexStr = HexUtil.encodeHexStr(new byte[] {bytes[7], bytes[8], bytes[9], bytes[10]});
        this.powerbankSn = Long.valueOf(snHexStr, 16).toString();
        if("0".equals(powerbankSn)){
            this.powerbankSn = "";
        }


        // 充电宝版本
        this.softVersion = bytes[12] & 0XFF;

        // 电量
        this.soc = bytes[13] & 0XFF;
        if(soc == 0XFF){
            this.soc = 0;
        }

        this.state = "0x" + ProtocolV1Utils.formatPrettyByte(bytes[11]);
        this.success = (bytes[11] == (byte) 0x01);
    }
}
