//package com.dudu.powerbank.protocol;
//
//import com.fazecast.jSerialComm.SerialPort;
//import com.fazecast.jSerialComm.SerialPortDataListener;
//import com.fazecast.jSerialComm.SerialPortEvent;
//
//import java.io.UnsupportedEncodingException;
//import java.nio.charset.StandardCharsets;
//import java.util.Arrays;
//
//public class SerialPortCommunicator {
//
//    private static final byte START_BYTE = 0x02;
//    private static final String HEADER = "PJ017000141000001";
//    private static final int BCC_LENGTH = 2; // 2-byte BCC
//
//    private static SerialPort serialPort;
//
//    public SerialPortCommunicator() throws UnsupportedEncodingException {
//    }
//
//    public static void connect(String portName) throws Exception {
//        serialPort = SerialPort.getCommPort(portName);
//        serialPort.setComPortParameters(115200, 8, SerialPort.ONE_STOP_BIT, SerialPort.NO_PARITY);
//        serialPort.openPort();
//        serialPort.addDataListener(new SerialPortDataListener() {
//            @Override
//            public int getListeningEvents() {
//                return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
//            }
//
//            @Override
//            public void serialEvent(SerialPortEvent event) {
//                if (event.getEventType() == SerialPort.LISTENING_EVENT_DATA_AVAILABLE) {
//                    byte[] buffer = new byte[1024]; // Use a reasonable buffer size
//                    int bytesRead = serialPort.readBytes(buffer, buffer.length);
//                    byte[] receivedData = Arrays.copyOf(buffer, bytesRead); // Trim the buffer to the actual number of bytes read
//                    processReceivedData(receivedData);
//                }
//            }
//        });
//    }
//
//    public static void sendJson(String json) throws Exception {
//        byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);
//        byte[] headerAndBody = concatenateArrays(HEADER.getBytes(StandardCharsets.UTF_8), jsonBytes);
//        byte[] bcc = calculateBCC(headerAndBody);
//        System.out.println(" 十六进制校验码："+ bytesToHex(bcc));
//        byte[] completeMessage = concatenateArrays(new byte[]{START_BYTE}, headerAndBody, bcc);
//
//        serialPort.writeBytes(completeMessage,1024);
//    }
//
//    public static String bytesToHex(byte[] bytes) {
//        StringBuilder hexString = new StringBuilder();
//        for (byte b : bytes) {
//            String hex = Integer.toHexString(0xff & b);
//            if (hex.length() == 1) {
//                hexString.append('0');
//            }
//            hexString.append(hex);
//        }
//        return hexString.toString();
//    }
//    private static byte[] calculateBCC(byte[] data) {
//        byte bcc = 0;
//        for (byte b : data) {
//            bcc ^= b;
//        }
//        return new byte[]{bcc};
//    }
////    private static byte[] calculateBCC(byte[] data) {
////        byte bcc = 0;
////        for (byte b : data) {
////            bcc ^= b;
////        }
////        return new byte[]{bcc, (byte) (bcc >> 8)}; // Little-endian BCC
////    }
//
//    private static void processReceivedData(byte[] receivedData) {
//        // Convert received data to ASCII string
//        String asciiResponse = new String(receivedData, StandardCharsets.US_ASCII);
//
//        System.out.println("Received response: " + asciiResponse);
//        // TODO: Implement your response processing logic here
//    }
//
//    private static byte[] concatenateArrays(byte[]... arrays) {
//        int totalLength = Arrays.stream(arrays).mapToInt(a -> a.length).sum();
//        byte[] result = new byte[totalLength];
//        int offset = 0;
//        for (byte[] array : arrays) {
//            System.arraycopy(array, 0, result, offset, array.length);
//            offset += array.length;
//        }
//        return result;
//    }
//
//    public static void main(String[] args) throws Exception {
//        // 端口
//        connect("COM7");
//        // 设置端口信息
//        String setConfigStr = "{\"version\":\"2.00\",\"request\":[{\"command\":\"SetConfiguration\",\"properties\":{\"configurations\":[{\"name\":\"preprocessingAmount\",\"value\":\"2000\"}]}}]}";
//
//        // 获取设备信息
//        String getConfigStr = "{\"version\":\"2.00\",\"request\":[{\"command\":\"GetTerminalInfo\"}]}";
//
//        // 获取卡号
//        String getCardStr = "{\"version\":\"2.00\",\"request\":[{\"command\":\"GetCardStatus\"}]}";
//        sendJson(setConfigStr);
//        sendJson(getConfigStr);
//        sendJson(getCardStr);
//    }
//
//
//}