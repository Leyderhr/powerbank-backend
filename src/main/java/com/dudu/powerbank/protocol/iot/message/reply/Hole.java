package com.dudu.powerbank.protocol.iot.message.reply;

import cn.hutool.core.util.HexUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class Hole {
    @Schema(description = "仓位地址")
    private int holeIndex;

    @Schema(description = "机芯板地址")
    private int controlIndex;

    @Schema(description = "状态信息")
    private int state;

    @Schema(description = "充电宝电流")
    private float powerbankCurr;

    @Schema(description = "充电宝电压")
    private float powerbankVolt;

    @Schema(description = "区域码,客户定制")
    private int area;

    @Schema(description = "充电宝SN", example = "90000010")
    private String powerbankSn;

    @Schema(description = "电量", example = "10")
    private int soc;

    @Schema(description = "温度", example = "16")
    private int temp;

    @Schema(description = "充电电压", example = "3.8")
    private float chargeVolt;

    @Schema(description = "充电电流", example = "1.2")
    private float chargeCurr;

    @Schema(description = "软件版本", example = "12")
    private int softVersion;

    @Schema(description = "仓位检测", hidden = true)
    private int sensor;

    @Schema(description = "HEX报文", hidden = true)
    private transient byte[] bytes;

    @Schema(description = "充电宝型号", example = "DD-007")
    private String model = "DD-007";

    public Hole(byte[] bytes) {
        this(bytes, 0);
    }

    public Hole(byte[] bytes, int controlIndex) {
        this.bytes = bytes;
        this.controlIndex = controlIndex;

        this.holeIndex = bytes[0] & 0XFF;
        this.state = bytes[1] & 0XFF;
        this.powerbankCurr = Float.valueOf(bytes[2] & 0XFF) / 10;
        this.powerbankVolt = Float.valueOf(bytes[3] & 0XFF) / 10;
        this.area = bytes[4] & 0XFF;

        String snHexStr = HexUtil.encodeHexStr(new byte[] {bytes[5], bytes[6], bytes[7], bytes[8]});
        this.powerbankSn = Long.valueOf(snHexStr, 16).toString();
        if("0".equals(powerbankSn)){
            this.powerbankSn = "";
        }

        this.soc = bytes[9] & 0XFF;
        if(soc == 0XFF){
            this.soc = 0;
        }

        this.temp = bytes[10] & 0XFF;
        if(temp == 0XFF){
            this.temp = 0;
        }

        this.chargeVolt = Float.valueOf(bytes[11] & 0XFF) / 10;
        this.chargeCurr = Float.valueOf(bytes[12] & 0XFF) / 10;
        this.softVersion = bytes[13] & 0XFF;
        this.sensor = bytes[14] & 0XFF;
    }
}