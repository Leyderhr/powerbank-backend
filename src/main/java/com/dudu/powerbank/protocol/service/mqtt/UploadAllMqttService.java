package com.dudu.powerbank.protocol.service.mqtt;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import com.dudu.powerbank.protocol.iot.message.SendCommand;
import com.dudu.powerbank.protocol.iot.message.reply.CheckReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.vo.MqttVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.BoundValueOperations;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class UploadAllMqttService extends MqttService {
    // 更新整机上报（发送）
    public MqttVO.UploadAllVO sendMessage(String clientId, String messageId) throws SerialPortException {
        MessageInfo messageInfo = MessageInfo.init(MessageInfo.Command.UPLOAD_ALL, messageId);

        String message = SendCommand.uploadAll().getMessage();
        messageInfo.setSendPayload(Base64Encoder.encode(message.getBytes()));       // 记录发送消息

        try {
            // 判断是否在线
            OnlineStatus onlineStatus = emqxApi.getOnlineStatus(clientId);
            if(onlineStatus != OnlineStatus.ONLINE){
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_OFFLINE);
                messageInfo.setErrorMessage(onlineStatus.getDescribe());
                return replyMessage(clientId, messageId);
            }

            // 缓存命令等待回复    867329046664384:CHECK:1111111111
            String key = super.getRedisKey(clientId, MessageInfo.Command.UPLOAD_ALL.name(), messageId);
            redisTemplate.opsForValue().set(key, "", MessageInfo.COMMAND_CHECK_TIMEOUT_MS, TimeUnit.MILLISECONDS);

            // 发送消息
            String topic = StrUtil.format(emqxConfig.getTopicGet(), clientId);
            HttpResponse response = emqxApi.sendMessage(clientId, topic, message, 1);
            if(!response.isOk()){
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_UNKNOW_ERROR);
                messageInfo.setErrorMessage("emqx error, http status -> " + response.getStatus());
                log.info(StrUtil.format("emqx error -- {} -- {}", response.getStatus(), response.body()));
                return replyMessage(clientId, messageId);
            }

            // 发送即默认回复
            messageInfo.setStep(MessageInfo.Step.REPLY);
            messageInfo.setFinishTime(System.currentTimeMillis());
            messageInfo.setState(true);
            messageInfo.setErrorCode(null);                             // 清除processing状态

        } catch (Exception e) {
            messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_UNKNOW_ERROR);
            messageInfo.setErrorMessage(e.getMessage());
            log.error("upload_all error",e);
        }
        finally {
            // 缓存messageInfo  867329046664384:message:1111111111
            super.cacheMessageInfo(clientId, messageId, messageInfo);
        }
        return replyMessage(clientId, messageId);
    }

    // 更新整机上报（回复）
    public MqttVO.UploadAllVO replyMessage(String clientId, String messageId) throws SerialPortException {
        MqttVO.UploadAllVO vo = new MqttVO.UploadAllVO();
        vo.setMessageId(messageId);

        MessageInfo messageInfo = super.getMessageInfo(clientId, messageId);
        if(messageInfo == null){
            vo.setErrorCode(MqttVO.ErrorCode.MESSAGE_NOT_FOUND);
            return vo;
        }

        vo.setMessageInfo(messageInfo);
        vo.setSuccess(true);                // 最终结果成功

        if(messageInfo.getErrorCode() != null){
            MqttVO.ErrorCode errorCode = MqttVO.ErrorCode.valueOf(messageInfo.getErrorCode().name());
            vo.setErrorCode(errorCode);     // 转换错误码
        }
        return vo;
    }


}
