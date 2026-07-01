package com.dudu.powerbank.protocol.notify;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class NotifyMessage<T> {
    /**
     *  命令类型
     */
    @AllArgsConstructor
    public enum MessageType {
        MESSAGE_RETURN( "充电宝归还"),
        MESSAGE_CHECK("查询仓位"),
        MESSAGE_CHECK_ALL("查询所有仓位"),
        MESSAGE_UPLOAD_ALL("整机上报"),
        MESSAGE_POPUP_HOLE("仓位弹出"),
        MESSAGE_POPUP_SN("SN弹出"),
        EVENT_ONLINE("设备上线"),
        EVENT_OFFLINE("设备上线");

        private final String describe;
    }


    @Schema(description = "回调消息ID，", example = "173401539112498")
    private String messageId;

    @Schema(description = "客户端ID", example = "867329046664384")
    private String clientId;

    @Schema(description = "消息类型", example = "MESSAGE_RETURN")
    private MessageType messageType;

    @Schema(description = "消息接收时间,可判断消息顺序的依据", example = "1734015392498")
    private Long uploadTime;

    @Schema(description = "回调时间,与消息顺序无关", example = "1734015392498")
    private Long notifyTime;

    @Schema(description = "消息实体")
    private T data;

}
