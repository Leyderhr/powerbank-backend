package com.dudu.powerbank.protocol.service.mqtt;

import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import com.dudu.powerbank.protocol.iot.message.SendCommand;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.vo.MqttVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class RebootMqttService extends MqttService {
    // 设备重启（发送）
    public MqttVO.RebootVO sendMessage(String clientId, String messageId) throws SerialPortException {
        MessageInfo messageInfo = MessageInfo.init(MessageInfo.Command.REBOOT, messageId);

        String message = SendCommand.reboot().getMessage();
        messageInfo.setSendPayload(Base64Encoder.encode(message.getBytes()));       // 记录发送消息

        try {
            // 判断是否在线
            OnlineStatus onlineStatus = emqxApi.getOnlineStatus(clientId);
            if(onlineStatus != OnlineStatus.ONLINE){
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_OFFLINE);
                messageInfo.setErrorMessage(onlineStatus.getDescribe());
                return replyMessage(clientId, messageId);
            }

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
            log.error("reboot error",e);
        }
        finally {
            // 缓存messageInfo  867329046664384:message:1111111111
            super.cacheMessageInfo(clientId, messageId, messageInfo);
        }
        return replyMessage(clientId, messageId);
    }

    // 设备重启（回复）
    public MqttVO.RebootVO replyMessage(String clientId, String messageId) throws SerialPortException {
        MqttVO.RebootVO vo = new MqttVO.RebootVO();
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
