package com.dudu.powerbank.protocol.iot;


public enum OnlineStatus {
    ERROR("未知错误"),
    ONLINE("在线"),
    OFFLINE("离线");

    private final String describe;

    private OnlineStatus(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    @Override
    public String toString() {
        return this.name() + ":" + this.describe;
    }
}

