package com.dudu.powerbank.protocol;

import cn.hutool.core.util.HexUtil;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortData;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

/**
 * Unit test for simple App.
 */
public class MessageTest
    extends TestCase
{
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public MessageTest(String testName )
    {
        super( testName );
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite()
    {
        return new TestSuite( MessageTest.class );
    }

    /**
     * Rigourous Test :-)
     */
    public void testApp()
    {
        assertTrue( true );
    }

    public void testCheck() throws SerialPortException {
        String receive = """
                A8 00 65 10 10 00 00 00 6E 6E 01 01 00 F1 04 05 8E 17 08 5F 18 00 00 CA 00 02 01 00 E1 04 05 8E 15 F0 63 18 00 00 CA 00 03 00 00 00 00 00 00 00 00 FF FF 00 00 00 80 04 01 00 EB 04 05 8D 99 F7 5F 18 00 00 CA 00 05 01 00 EA 04 05 8D FC 12 5F 18 00 00 CA 00 06 01 00 B6 04 05 8D 93 E7 1A 1C 32 14 CA 00 88""";

        // 输出十六进制数据
        byte[] bytes = ProtocolV1Utils.hexStrToBytes(receive);
        System.out.println("输出十六进制数据: " + ProtocolV1Utils.formatPrettyBytes(bytes));

        // 检查校验码
        SerialPortData serialPortData = new SerialPortData(bytes);
        byte verify = SerialPortData.checkVerify(bytes, false);
        System.out.println("检查校验码：" + HexUtil.encodeHexStr(new byte[] {verify}));

        // 重新构造
        SerialPortData serialPortData1 = new SerialPortData(serialPortData.getCmd(), serialPortData.getData());
        System.out.println("重新构造：" + ProtocolV1Utils.formatPrettyBytes(serialPortData1.getBytes()));
    }
    public void testPopup() throws SerialPortException {
        String send = """
                {"cmd":"popup","data":"1","io":"0"}
                """;
        String receive = """
                A8 00 07 20 10 01 20""";

        // 输出十六进制数据
        byte[] bytes = ProtocolV1Utils.hexStrToBytes(receive);
        System.out.println("输出十六进制数据: " + ProtocolV1Utils.formatPrettyBytes(bytes));

        // 检查校验码
        SerialPortData serialPortData = new SerialPortData(bytes);
        byte verify = SerialPortData.checkVerify(bytes, false);
        System.out.println("检查校验码：" + HexUtil.encodeHexStr(new byte[] {verify}));

        // 重新构造
        SerialPortData serialPortData1 = new SerialPortData(serialPortData.getCmd(), serialPortData.getData());
        System.out.println("重新构造：" + ProtocolV1Utils.formatPrettyBytes(serialPortData1.getBytes()));
    }

}
