package com.dudu.powerbank.protocol.iot.message.serialport;

/**
 * 自定义状态
 * 200：接口正常请求并返回
 * 4XX：客户端非法请求
 * 5XX：服务器运行错误
 * org.springframework.http.HttpStatus(自定义状态需与服务器区分开)
 */

public enum SerialPortError {
    UNKNOW(-1, "未知错误"),

    HEAD_CODE(100,"头码校验失败"),

    PACKAGE_SIZE(101,"包长度校验失败"),

    VERIFY(102,"补码校验失败"),

    CMD(103, "命令不匹配");



    private final int code;
    private final String msg;

    SerialPortError(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
