package com.dudu.powerbank.protocol.service.mqtt;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.codec.Base64Encoder;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.iot.EMQXApi;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import com.dudu.powerbank.protocol.iot.message.SendCommand;
import com.dudu.powerbank.protocol.iot.message.reply.PopupSnReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.vo.MqttVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.BoundValueOperations;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class PupupSnMqttService extends MqttService {
    @Autowired
    private EMQXApi emqxApi;

    // 查询机柜信息（发送）
    public MqttVO.PopupSnVO sendMessage(String clientId, String messageId, String sn) throws SerialPortException {
        log.info("MQTT popup SN command initiated - clientId: {}, messageId: {}, sn: {}", clientId, messageId, sn);
        
        MessageInfo messageInfo = MessageInfo.init(MessageInfo.Command.POPUP_SN, messageId);

        String message = SendCommand.popupSN(sn).getMessage();
        messageInfo.setSendPayload(Base64Encoder.encode(message.getBytes()));               // 记录发送消息
        log.debug("MQTT popup SN command prepared - clientId: {}, sn: {}, payload: {}", clientId, sn, message);

        try {
            // 判断是否在线
            OnlineStatus onlineStatus = emqxApi.getOnlineStatus(clientId);
            if(onlineStatus != OnlineStatus.ONLINE){
                log.warn("MQTT popup SN command failed - clientId: {} is offline, status: {}", clientId, onlineStatus);
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_OFFLINE);
                messageInfo.setErrorMessage(onlineStatus.getDescribe());
                return replyMessage(clientId, messageId);
            }
            log.debug("MQTT popup SN command - device online confirmed: {}", clientId);

            // 缓存命令等待回复 El comando de caché espera respuesta   867329046664384:POPUP_SN:1111111111
            String key = super.getRedisKey(clientId, MessageInfo.Command.POPUP_SN.name(), messageId);
            redisTemplate.opsForValue().set(key, "", MessageInfo.COMMAND_POPUP_SN_TIMEOUT_MS, TimeUnit.MILLISECONDS);

            // 发送消息  Enviando un mensaje
            String topic = StrUtil.format(emqxConfig.getTopicGet(), clientId);
            HttpResponse response = emqxApi.sendMessage(clientId, topic, message, 1);
            if(!response.isOk()){
                log.error("MQTT popup SN command send failed - clientId: {}, sn: {}, httpStatus: {}, response: {}", 
                    clientId, sn, response.getStatus(), response.body());
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_UNKNOW_ERROR);
                messageInfo.setErrorMessage("emqx error, http status -> " + response.getStatus());
                return replyMessage(clientId, messageId);
            }
            log.info("MQTT popup SN command sent successfully - clientId: {}, messageId: {}, sn: {}, topic: {}", 
                clientId, messageId, sn, topic);

            // 设置超时时间 Establecer un tiempo de espera
            messageInfo.setTimeoutTime(System.currentTimeMillis() + MessageInfo.COMMAND_POPUP_SN_TIMEOUT_MS);
            mqttTaskThreadPool.submit(new Thread(()-> {
                handlerMessage(clientId, messageId);
            }));

            int waitTime = 5000; // 5 segundos
            Thread.sleep(waitTime);

        } catch (Exception e) {
            log.error("MQTT popup SN command error - clientId: {}, messageId: {}, sn: {}, error: {}", 
                clientId, messageId, sn, e.getMessage(), e);
            messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_UNKNOW_ERROR);
            messageInfo.setErrorMessage(e.getMessage());
        }
        finally {
            // 缓存messageInfo   867329046664384:messageInfo:1111111111
            super.cacheMessageInfo(clientId, messageId, messageInfo);
        }
        return replyMessage(clientId, messageId);
    }

    private void handlerMessage(String clientId, String messageId){
        try {
            // 缓存命令等待回复   867329046664384:POPUP_SN:1111111111
            String key = super.getRedisKey(clientId, MessageInfo.Command.POPUP_SN.name(), messageId);
            BoundValueOperations commandCache = redisTemplate.boundValueOps(key);

            // 尝试3秒获取MessageInfo
            MessageInfo messageInfo = null;
            for(int i = 0; i < 6; i ++) {
                Thread.sleep(100);
                messageInfo = super.getMessageInfo(clientId, messageId);
                if(messageInfo != null){
                    break;
                }
            }
            if(messageInfo == null){
                log.info("获取messageInfo失败 - clientId -> {}  messageId -> {}", clientId,  messageId);
                return;
            }

            while (!Thread.interrupted()) {
                String replyPayload = (String) commandCache.get();

                if (StrUtil.isNotBlank(replyPayload)) {
                    log.info("MQTT popup SN response received - clientId: {}, messageId: {}", clientId, messageId);
                    messageInfo.setStep(MessageInfo.Step.REPLY);
                    messageInfo.setErrorCode(null);                             // 清除processing状态
                    messageInfo.setState(true);
                    messageInfo.setFinishTime(System.currentTimeMillis());
                    messageInfo.setReplyPayload(replyPayload);

                    commandCache.expire(-1, TimeUnit.MILLISECONDS);      // 删除命令缓存
                    super.cacheMessageInfo(clientId, messageId, messageInfo);    // 修改消息缓存

                    log.debug("MQTT popup SN response processed successfully - clientId: {}, messageId: {}", clientId, messageId);
                    return;
                }

                // 超时处理
                if(System.currentTimeMillis() > messageInfo.getTimeoutTime()){
                    log.warn("MQTT popup SN timeout - clientId: {}, messageId: {}, timeoutMs: {}", 
                        clientId, messageId, MessageInfo.COMMAND_POPUP_SN_TIMEOUT_MS);
                    if(StrUtil.isNotBlank(replyPayload)){
                        messageInfo.setReplyPayload(replyPayload);
                    }
                    messageInfo.setStep(MessageInfo.Step.REPLY);
                    messageInfo.setErrorCode(MessageInfo.ErrorCode.REPLY_TIMEOUT);
                    messageInfo.setFinishTime(System.currentTimeMillis());

                    super.cacheMessageInfo(clientId, messageId, messageInfo);       // 修改消息缓存 Modificar la caché de mensajes
                    commandCache.expire(-1, TimeUnit.MILLISECONDS);         // 删除命令缓存 Elimine la caché de comandos.
                    return;
                }

                // 休眠等待 Esperando
                Thread.sleep(500);
                log.trace("MQTT popup SN waiting for response - clientId: {}, messageId: {}, remainingSeconds: {}", 
                    clientId, messageId, (messageInfo.getTimeoutTime() - System.currentTimeMillis())/1000);
            }
        }
        catch (Exception e){
            log.error("MQTT popup SN handler error - clientId: {}, messageId: {}, error: {}", 
                clientId, messageId, e.getMessage(), e);
        }
    }

    // 查询机柜信息（回复）
    public MqttVO.PopupSnVO replyMessage(String clientId, String messageId) throws SerialPortException {
        MqttVO.PopupSnVO vo = new MqttVO.PopupSnVO();
        vo.setMessageId(messageId);

        MessageInfo messageInfo = super.getMessageInfo(clientId, messageId);
        if(messageInfo == null){
            vo.setErrorCode(MqttVO.ErrorCode.MESSAGE_NOT_FOUND);
            return vo;
        }
        vo.setMessageInfo(messageInfo);

        if(StrUtil.isNotBlank(messageInfo.getReplyPayload())){
            PopupSnReply popupSnReply = new PopupSnReply(Base64Decoder.decode(messageInfo.getReplyPayload()));
            vo.setPopupSnReply(popupSnReply);
            
            if(popupSnReply.isSuccess()){
                log.info("MQTT popup SN successful - clientId: {}, messageId: {}, sn: {}", 
                    clientId, messageId, popupSnReply.getPowerbankSn());
                vo.setSuccess(true);        // 最终结果成功
            }
            else{
                log.warn("MQTT popup SN device failure - clientId: {}, messageId: {}, sn: {}", 
                    clientId, messageId, popupSnReply.getPowerbankSn());
                vo.setErrorCode(MqttVO.ErrorCode.DEVICE_FAILURE);
            }
        }

        if(messageInfo.getErrorCode() != null){
            MqttVO.ErrorCode errorCode = MqttVO.ErrorCode.valueOf(messageInfo.getErrorCode().name());
            vo.setErrorCode(errorCode);     // 转换错误码
        }
        return vo;
    }


}
