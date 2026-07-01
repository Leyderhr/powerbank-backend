package com.dudu.powerbank.protocol.iot.message.reply;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortData;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

@Data
@NoArgsConstructor
public class CheckReply{
    @Schema(description = "HEX报文", hidden = true)
    private transient byte[] bytes;

    @Schema(description = "机芯板信息")
    private List<Control> controlList = new ArrayList<>();

    @Schema(description = "仓位信息")
    private List<Hole> holeList = new ArrayList<>();

    @Schema(description = "结果,true:成功 false:失败", example = "1")
    private boolean success;


    public CheckReply(byte[] bytes) throws SerialPortException {
        this.bytes = bytes;

        // 自定义数据解析
        SerialPortData serialPortData = new SerialPortData(bytes);
        byte[] data = serialPortData.getData();
        boolean androidCheck = data.length == 81 ? true : false;

        // 计算单个控制板，有多少个仓位
        int _offset = 0;
        while (true){
            if(_offset + 6 > data.length - 1){   // 控制板信息，6个字节
                break;
            }
            byte[] controlBytes = ArrayUtil.sub(data, _offset, _offset + 6);
            Control control = new Control(controlBytes);
            controlList.add(control);

            // System.out.println(StrUtil.format("控制板信息 - {}", ProtocolV1Utils.formatPrettyBytes(controlBytes)));

            _offset += 6;   // 仓位信息，15个字节
            int lastHoleIndex = -1;  // 仓位地址，判断连号
            while (true){
                if(_offset + 15 > data.length){   // 仓位信息，15个字节
                    break;
                }

                byte[] holeBytes = ArrayUtil.sub(data, _offset, _offset + 15);

                // 标记安卓check查询、或第一次执行、或仓位连号则通过
                if(androidCheck || lastHoleIndex == -1 || (lastHoleIndex + 1 == (holeBytes[0] & 0xFF))){
                    Hole hole = new Hole(holeBytes, control.getControlIndex());
                    holeList.add(hole);

                    // System.out.println(StrUtil.format("仓位信息 - {}", ProtocolV1Utils.formatPrettyBytes(holeBytes)));

                    _offset += 15;
                    lastHoleIndex = holeBytes[0] & 0xFF;
                }
                else {
                    break;
                }
            }
        }

        // 前期默认 true
        this.success = true;
    }
}
