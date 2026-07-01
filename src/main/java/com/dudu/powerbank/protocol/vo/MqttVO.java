package com.dudu.powerbank.protocol.vo;

import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import com.dudu.powerbank.protocol.iot.message.reply.CheckReply;
import com.dudu.powerbank.protocol.iot.message.reply.PopupHoleReply;
import com.dudu.powerbank.protocol.iot.message.reply.PopupSnReply;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class MqttVO {
    @AllArgsConstructor
    public enum ErrorCode{
        SEND_OFFLINE("发送设备离线"),
        SEND_TIMEOUT("发送命令超时"),
        SEND_UNKNOW_ERROR("发送未知错误"),
        PROCESSING("等待命令回复"),
        REPLY_TIMEOUT("回复结果超时"),
        REPLY_UNKNOW_ERROR("回复未知异常"),
        MESSAGE_NOT_FOUND("消息ID过期或不存在"),
        DEVICE_FAILURE("设备操控失败");

        private final String describe;
//        @Override
//        public String toString() {
//            return this.name() + ":" + this.describe;
//        }
    }

    @Data
    public static class BaseVO {
        @Schema(description = "消息ID, 调用方保证唯一")
        private String messageId;

        @Schema(description = "消息内容")
        private MessageInfo messageInfo;

        @Schema(description = "命令状态,true:成功,false:失败")
        private boolean success;

        @Schema(description = "错误码")
        private ErrorCode errorCode;
    }

    @Data
    public static class CheckVO extends BaseVO {
        @Schema(description = "回复内容 Contenido de la respuesta")
        private CheckReply checkReply;
    }

    @Data
    public static class PopupHoleVO extends BaseVO {
        @Schema(description = "回复内容")
        private PopupHoleReply popupHoleReply;
    }

    @Data
    public static class PopupSnVO extends BaseVO {
        @Schema(description = "回复内容")
        private PopupSnReply popupSnReply;
    }

    @Data
    public static class UploadAllVO extends BaseVO {
    }

    @Data
    public static class RebootVO extends BaseVO {

    }



}
