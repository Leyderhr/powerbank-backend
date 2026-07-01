package com.dudu.powerbank.protocol.iot.message.serialport;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ByteUtil;
import cn.hutool.core.util.HexUtil;
import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;

@Slf4j
@Data
public class SerialPortData {
    private byte[] bytes;
    private byte head = (byte)0xA8;
    private byte[] length;
    private byte cmd;
    private byte[] data;
    private byte verify;

    public static byte checkCmd(byte[] bytes){
        if(bytes == null || bytes.length < 5 ){
            return (byte) -1;
        }
        return bytes[3];
    }

    /**
     * 取反+1
     * @return
     */
    public static byte checkVerify(byte[] bytes, boolean includeLastByte){
        byte result = 0;
        int length = includeLastByte ? bytes.length : (bytes.length - 1);
        for(int i = 0; i < length; i ++){
            result += bytes[i];
        }
        result = (byte) ~result;
        result += (byte) 1;
        return result;
    }

    public SerialPortData(byte[] bytes) throws SerialPortException {
        this.bytes = bytes;

        if(bytes.length < 6){
            log.warn("接收数据:{}", ProtocolV1Utils.formatPrettyBytes(bytes));
            throw new SerialPortException(SerialPortError.PACKAGE_SIZE);
        }

        if(bytes[0] != head){
            log.warn("接收数据:{}", ProtocolV1Utils.formatPrettyBytes(bytes));
            throw new SerialPortException(SerialPortError.VERIFY);
        }

        this.length = new byte[]{bytes[1], bytes[2]};
        short packageLength = ProtocolV1Utils.bytesToShort(this.length);
        if(packageLength != bytes.length){
            log.warn("接收数据:{}", ProtocolV1Utils.formatPrettyBytes(bytes));
            throw new SerialPortException(SerialPortError.PACKAGE_SIZE);
        }
//
        this.cmd = bytes[3];
        this.data =ArrayUtil.sub(this.bytes, 4, bytes.length - 1);
        this.verify = bytes[bytes.length - 1];

        byte packageVerify = checkVerify(bytes, false);
        if(this.verify != packageVerify){
            log.warn("接收数据:{} - \r\n0x{}!= 0x{} ", ProtocolV1Utils.formatPrettyBytes(bytes),
                    HexUtil.encodeHexStr(new byte[] {this.verify}, false),
                    HexUtil.encodeHexStr(new byte[] {packageVerify}, false));
            throw new SerialPortException(SerialPortError.VERIFY);
        }
    }

    public SerialPortData(byte cmd, byte[] data) {
        this.cmd = cmd;
        this.data = data;

        int length = data.length + 5;    // 头码1 + 命令1 + 长度2 + 校验码1 = 5
        byte[] bytes = new byte[length];

        // 头码
        bytes[0] = head;

        // 包长度
        byte[] lengthBytes = ProtocolV1Utils.shortToBytes((short) length);
        bytes[1] = lengthBytes[0];
        bytes[2] = lengthBytes[1];

        // 命令名称
        bytes[3] = cmd;

        // 自定义数据
        for(int i = 0; i< data.length; i ++){
            bytes[i + 4] = data[i];
        }

        // 校验码
        byte verify = checkVerify(bytes, false);
        bytes[length-1] = verify;

        this.bytes = bytes;
    }

    public static void main(String[] args) throws Exception {
          byte[] bytes1 = new byte[]{(byte) 0x00,(byte) 0xFF};
 //       System.out.println(ProtocolV1Utils.bytesToInt(bytes1));

//        String hexs = "A6 0A 10 01 07 02 08 00 00";
//        hexs = "A8 00 65 10 01 00 00 01 01 02 01 01 00 00 01 00 98 98 CC 64 1A 32 0F 01 01 02 01 00 00 01 00 98 9A 51 64 1B 32 0F 01 01 03 01 00 00 01 00 98 98 FB 64 1B 32 0F 01 01 04 01 00 00 01 00 98 99 AE 64 1C 32 0F 01 01 05 01 00 00 01 00 98 97 BE 63 1B 32 0F 01 01 06 01 00 00 98 9E 7E 04 00 00 00 00 00 01 01 C5";
//        byte[] bytes = ByteUtils.toBytes(hexs);
//
//
//        ReceiveUpload receiveUpload = new ReceiveUpload(new byte[]{});
//
//        System.out.println(receiveUpload);


//        System.out.println(SerialPortData.getNOT1Value(bbb));
//        System.out.println(hexs + " " + ByteUtils.to16Hex(SerialPortData.getNOT1Value(bbb)));
//
//        String data = "qADFEBAAAAAcHAEBAJcRAJqSSgMeMgAEAAIAAAAAAAAAAP////8AAAMBALYRAJqW6TQdMhEEAAQBAJcRAJqo7QMdMgAEAAUAAAAAAAAAAP////8AAAYBAJgRAJqmMgMcMgAEAGAAAAAcHB8AAAAAAAAAAP////8AACABALwRAJqobzAfMgAEACEAAAAAAAAAAP////8AACIBAJcRAJqVfgMdMgAEACMBALsRAJp5by0eMgAEACQAAAAAAAAAAP////8AAMs=";
//
//        byte[]  dd = Base64.getDecoder().decode(data);
//
//        ReceiveUpload receiveUpload = new ReceiveUpload(dd);
//
//        for(Powerbank item : receiveUpload.getPowerbanks()) {
//            System.out.println(ToStringBuilder.reflectionToString(item, ToStringStyle.NO_CLASS_NAME_STYLE));
//        }




//        String hexs = "A8 00 A7 10 10 2D 02 64 06 01 01 01 00 00 01 01 C9 C4 9C 64 1D 31 00 66 01 02 01 00 00 01 01 C9 C4 A3 1A 24 31 0D 66 01 03 01 00 00 01 01 C9 C7 A3 64 1E 31 00 66 01 04 01 00 00 01 01 C9 C7 B2 64 1C 31 00 66 01 05 00 00 00 00 00 00 00 00 FF FF FF FF 00 00 20";
//        byte[] bytes = ByteUtils.toBytes(hexs);
//        SerialPortData serialPortData = new SerialPortData(bytes);
//
//        ReceiveUpload uploadMessage = new ReceiveUpload(bytes);
//
//        System.out.println(uploadMessage.getPowerbankByPower(10));
//
//        System.out.println(ByteUtils.getJavaInt(new int[]{0X01,0X31,0X38,0X5E}));
//        System.out.println(ByteUtils.to16Hexs(ByteUtils.getMcuInt(100, 4)));


//        String str = "{\"code\":200,\"type\":0,\"data\":\"http://www.dudubox.com\",\"msg\":\"OK\",\"time\":1550308989448}";
//        //String str = "1234中华人民共和国怎么将汉字转换成";
//        byte[] b =  str.getBytes("UTF-8");
//        System.out.println(ByteUtils.to16Hexs(b));

        //String str = "{\"code\":200,\"type\":0,\"data\":\"http://www.dudubox.com\",\"msg\":\"OK\",\"time\":1550308989448}";
//        byte[] bb =  str.getBytes("ascii");
//        System.out.println(ByteUtils.to16Hexs(bb));


//        byte[] aa = ByteUtils.toBytes(new int[]{0xE7, 0x8F,0xA0});
//        System.out.println(new String(aa, StandardCharsets.UTF_8));

        //System.out.println(ByteUtils.to16Hexs(getMcuInt(100)));
//        int length = 1000;
//
//        System.out.println(length);
//
//        int[] ints = getMcuInt(1000);
//
//        System.out.println(ByteUtils.to16Hexs(ints));
//        System.out.println(getJavaInt(ints));
//
//        System.out.println(ByteUtils.to16Hex(getNOT1Value(new int[]{0XA8,0X00,0X07,0X20,0X10,0X04,0X00})));

//        SerialPortData serialPortData1 = new SerialPortData(0X20, new int[]{0X10, 0X04});
//        System.out.println(ByteUtils.to16Hexs(serialPortData1.getInts()));
//
//        SerialPortData serialPortData2 = new SerialPortData(ByteUtils.toBytes(new int[]{0XA8,0X00,0X07,0X20,0X10,0X04, 0X1D}));
//        System.out.println(ByteUtils.to16Hexs(serialPortData2.getInts()));
//        System.out.println(ByteUtils.to16Hexs(serialPortData2.getData()));


//        String path = "/Users/zhu/ReceiveUpload3.txt";
//        String hexs = "A8 00 C5 10 10 00 00 00 28 28 01 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 02 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 03 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 04 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 05 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 06 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 60 00 00 00 28 28 1F 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 20 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 21 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 22 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 23 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 24 00 00 00 00 00 00 00 00 FF FF FF FF 00 80 C5";
//
//        File file = new File(path);    //1、建立连接
//        OutputStream os = null;
//        try {
//            os = new FileOutputStream(file,false);
//            byte[] bytes = ByteUtils.toBytes(hexs);
//            os.write(bytes, 0, bytes.length);    //3、写入文件
//            os.flush();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }finally {
//            if (os != null) {
//                try {
//                    os.close();
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//        }

    }

//    public byte[] getBytes() {
//        return bytes;
//    }
//
//    public int getHead() {
//        return head;
//    }
//
//    public int getCmd() {
//        return cmd;
//    }
//
//    public int[] getData() {
//        return data;
//    }
//
//    public int getNot1() {
//        return not1;
//    }
//
//    public int[] getInts() {
//        return ints;
//    }
//
//    public int[] getLength() {
//        return length;
//    }

}
