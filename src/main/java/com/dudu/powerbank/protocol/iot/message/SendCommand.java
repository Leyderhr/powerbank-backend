package com.dudu.powerbank.protocol.iot.message;

import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class SendCommand {
    private String cmd;
    private String data;
    private String io;
    private String message;

    public SendCommand(String cmd) {
        this.cmd = cmd;
    }

    public static SendCommand check(){
        SendCommand sendCommand = new SendCommand("check");
        sendCommand.setMessage("{\"cmd\":\"check\"}");
        return sendCommand;
    }

    public static SendCommand checkAll(){
        SendCommand sendCommand = new SendCommand("check_all");
        sendCommand.setMessage("{\"cmd\":\"check_all\"}");
        return sendCommand;
    }

    public static SendCommand popupHole(String data, String io){
        SendCommand sendCommand = new SendCommand("popup");
        sendCommand.setData(data);
        sendCommand.setIo(io);
        sendCommand.setMessage(StrUtil.format("{\"cmd\":\"popup\",\"data\":\"{}\",\"io\":\"{}\"}", data, io));
        return sendCommand;
    }

    public static SendCommand popupSN(String data){
        SendCommand sendCommand = new SendCommand("popup");
        sendCommand.setData(data);
        sendCommand.setMessage(StrUtil.format("{\"cmd\":\"popup_sn\",\"data\":\"{}\"}", data));
        return sendCommand;
    }

    // 更新整机上报
    public static SendCommand uploadAll(){
        SendCommand sendCommand = new SendCommand("upload_all");
        sendCommand.setMessage("{\"cmd\":\"upload_all\"}");
        return sendCommand;
    }

    // 重启设备
    public static SendCommand reboot(){
        SendCommand sendCommand = new SendCommand("reboot");
        sendCommand.setMessage("{\"cmd\":\"reboot\"}");
        return sendCommand;
    }

    // 更新屏幕广告
    public static SendCommand loadAd(){
        SendCommand sendCommand = new SendCommand("load_ad");
        sendCommand.setMessage("{\"cmd\":\"load_ad\"}");
        return sendCommand;
    }

}
