package com.dudu.powerbank.protocol.iot.message.serialport;


public class SerialPortException extends Exception {
    private SerialPortError serialPortError;

    public SerialPortException(SerialPortError serialPortError) {
        super(serialPortError.getMsg());
        this.serialPortError = serialPortError;
    }

    public SerialPortException(SerialPortError serialPortError, String message) {
        super(message);
        this.serialPortError = serialPortError;
    }

    public SerialPortError getSerialPortError(){
        return serialPortError;
    }

    public static void main(String[] args) {
//
//        HttpClientResult data = HttpClientUtil.get("https://iot.cn-shanghai.aliyuncs.com/?Action=RegisterDevice&ProductKey=a1dIHVFtTQw&DeviceName=352681099909054&Format=JSON&Version=2018-01-20&AccessKeyId=LTAIKdUGsQXTXKVQ&Signature=vx%2BveYvbGb%2Fabb%2BECLE%2BmMLqNj8%3D&SignatureMethod=HMAC-SHA1&Timestamp=2019-10-14T09:05:23Z&SignatureVersion=1.0&SignatureNonce=157104392323916263&RegionId=cn-shanghai");
//        System.out.println(data);
    }

}
