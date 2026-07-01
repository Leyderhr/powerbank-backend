package com.dudu.powerbank.protocol.iot.message;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class MessageInfo {
    public final static Integer MESSAGE_INFO_CACHE_MS = 120 * 1000;     // MessageInfo缓存时间

    public final static Integer COMMAND_CHECK_TIMEOUT_MS = 30 * 1000;           // 命令超时时间: check、check_all
    public final static Integer COMMAND_POPUP_HOLE_TIMEOUT_MS = 30 * 1000;      // 命令超时时间: popup_hole
    public final static Integer COMMAND_POPUP_SN_TIMEOUT_MS = 30 * 1000;        // 命令超时时间: popup_sn

    /**
     *  命令类型
     */
    @AllArgsConstructor
    public enum Command {
        CHECK("查询机柜"),
        CHECK_ALL("查询机柜"),
        POPUP_HOLE("仓位弹出"),
        POPUP_SN("SN号弹出"),
        UPLOAD_ALL("更新整机上报"),
        REBOOT("重启设备");

        private final String describe;
//        @Override
//        public String toString() {
//            return this.name() + ":" + this.describe;
//        }
    }

    /**
     *  命令收发进度
     */
    @AllArgsConstructor
    public enum Step {
        SEND("发送"),   // 发送
        REPLY("已回复");  // 回复

        private final String describe;
//        @Override
//        public String toString() {
//            return this.name() + ":" + this.describe;
//        }
    }

    /**
     * 执行状态
     */
    @AllArgsConstructor
    public enum ErrorCode{
        SEND_OFFLINE("发送设备离线"),
        SEND_TIMEOUT("发送命令超时"),
        SEND_UNKNOW_ERROR("发送未知错误"),
        PROCESSING("等待命令回复"),
        REPLY_TIMEOUT("回复结果超时"),
        REPLY_UNKNOW_ERROR("回复未知异常");

        private final String describe;
//        @Override
//        public String toString() {
//            return this.name() + ":" + this.describe;
//        }
    }

    @Schema(description = "发送消息内容,Base64")
    private String sendPayload;

    @Schema(description = "回复消息内容,Base64")
    private String replyPayload;

    @Schema(description = "消息ID")
    private String messageId;

    @Schema(description = "命令类型")
    private Command command;

    @Schema(description = "执行进度")
    private Step step;

    @Schema(description = "开始时间（毫秒）")
    private Long startTime = 0L;

    @Schema(description = "完成时间（毫秒）")
    private Long finishTime = 0L;

    @Schema(description = "命令超时时间（毫秒）")
    private Long timeoutTime = 0L;

    @Schema(description = "剩余查询MessgeId时间（秒）")
    private Long ttl = 0L;

    @Schema(description = "执行结果")
    private Boolean state = false;

    /**
     * 执行失败原因
     */
    @Schema(description = "执行失败错误码")
    private MessageInfo.ErrorCode errorCode;

    @Schema(description = "执行失败原因")
    private String errorMessage = "";

    // 初始化数据
    public static MessageInfo init(Command command, String messageId){
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setCommand(command);
        messageInfo.setMessageId(messageId);
        messageInfo.setStep(Step.SEND);
        messageInfo.setErrorCode(ErrorCode.PROCESSING);
        messageInfo.setStartTime(System.currentTimeMillis());

        return messageInfo;

    }
}
