package com.dudu.powerbank.protocol.iot;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.HexUtil;
import cn.hutool.json.JSONConfig;

import java.util.ArrayList;
import java.util.List;

public class ProtocolV1Utils {

    public static String formatPrettyByte(byte _byte) {
        String data = HexUtil.encodeHexStr(new byte[] {_byte}, false);
        return data;
    }

    public static String formatPrettyBytes(byte[] bytes) {
        char[] hexs = HexUtil.encodeHex(bytes, false);
        List<String> hexList = new ArrayList<>();
        for(int i = 0; i < hexs.length / 2; i ++){
            hexList.add(hexs[i * 2] + "" + hexs[i * 2 + 1]);
        }

        String data = CollectionUtil.join(hexList, " ");
        return data;
    }

    public static short bytesToShort(byte[] bytes){
        String hexStr = HexUtil.encodeHexStr(bytes);
        short data = Short.valueOf(hexStr, 16);
        return data;
    }

    public static byte[] shortToBytes(short number){
        byte[] data = new byte[2];
        if(number < 0 || number > 0xFFFF) {
            return data;
        }
        byte[] bytes = HexUtil.decodeHex(HexUtil.toHex(number));
        data[0] = bytes.length == 1 ? 0 : bytes[0];
        data[1] = bytes.length == 1 ? bytes[0] : bytes[1];
        return data;
    }

    public static byte[] hexStrToBytes(String hexStr){
        String str = hexStr.replaceAll(" ", "");
        byte[] data = HexUtil.decodeHex(str);
        return data;
    }
}
