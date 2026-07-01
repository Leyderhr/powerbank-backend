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
import com.dudu.powerbank.protocol.iot.message.reply.PopupHoleReply;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.vo.MqttVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.BoundValueOperations;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class PupupHoleMqttService extends MqttService {
    @Autowired
    private EMQXApi emqxApi;

    // 查询机柜信息（发送）
    public MqttVO.PopupHoleVO sendMessage(String clientId, String messageId, Integer hole) throws SerialPortException {
        MessageInfo messageInfo = MessageInfo.init(MessageInfo.Command.POPUP_HOLE, messageId);

        String message = SendCommand.popupHole(String.valueOf(hole), "0").getMessage();
        messageInfo.setSendPayload(Base64Encoder.encode(message.getBytes()));               // 记录发送消息

        try {
            // 判断是否在线
            OnlineStatus onlineStatus = emqxApi.getOnlineStatus(clientId);
            if(onlineStatus != OnlineStatus.ONLINE){
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_OFFLINE);
                messageInfo.setErrorMessage(onlineStatus.getDescribe());
                return replyMessage(clientId, messageId);
            }

            // 缓存命令等待回复    867329046664384:POPUP_HOLE:1111111111
            String key = super.getRedisKey(clientId, MessageInfo.Command.POPUP_HOLE.name(), messageId);
            redisTemplate.opsForValue().set(key, "", MessageInfo.COMMAND_POPUP_HOLE_TIMEOUT_MS, TimeUnit.MILLISECONDS);

            // 发送消息
            String topic = StrUtil.format(emqxConfig.getTopicGet(), clientId);
            HttpResponse response = emqxApi.sendMessage(clientId, topic, message, 1);
            if(!response.isOk()){
                messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_UNKNOW_ERROR);
                messageInfo.setErrorMessage("emqx error, http status -> " + response.getStatus());
                log.info(StrUtil.format("emqx error -- {} -- {}", response.getStatus(), response.body()));
                return replyMessage(clientId, messageId);
            }

            // 设置超时时间
            messageInfo.setTimeoutTime(System.currentTimeMillis() + MessageInfo.COMMAND_POPUP_HOLE_TIMEOUT_MS);
            mqttTaskThreadPool.submit(new Thread(()-> {
                handlerMessage(clientId, messageId);
            }));

        } catch (Exception e) {
            messageInfo.setErrorCode(MessageInfo.ErrorCode.SEND_UNKNOW_ERROR);
            messageInfo.setErrorMessage(e.getMessage());
            log.error("sendPopupHole error",e);
        }
        finally {
            // 缓存messageInfo 67329046664384:messageInfo:1111111111
            super.cacheMessageInfo(clientId, messageId, messageInfo);
        }
        return replyMessage(clientId, messageId);
    }

    private void handlerMessage(String clientId, String messageId){
        try {
            // 缓存命令等待回复   867329046664384:POPUP_HOLE:1111111111
            String key = super.getRedisKey(clientId, MessageInfo.Command.POPUP_HOLE.name(), messageId);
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
                    messageInfo.setStep(MessageInfo.Step.REPLY);
                    messageInfo.setState(true);
                    messageInfo.setErrorCode(null);                             // 清除processing状态
                    messageInfo.setFinishTime(System.currentTimeMillis());
                    messageInfo.setReplyPayload(replyPayload);

                    commandCache.expire(-1, TimeUnit.MILLISECONDS);      // 删除命令缓存
                    super.cacheMessageInfo(clientId, messageId, messageInfo);    // 修改消息缓存

                    log.info("接收消息返回处理成功 - clientId -> {}  messageId -> {}  {}", clientId,  messageId,  JSONUtil.toJsonStr(messageInfo));
                    return;
                }

                // 超时处理
                if(System.currentTimeMillis() > messageInfo.getTimeoutTime()){
                    if(StrUtil.isNotBlank(replyPayload)){
                        messageInfo.setReplyPayload(replyPayload);
                    }
                    messageInfo.setStep(MessageInfo.Step.REPLY);
                    messageInfo.setErrorCode(MessageInfo.ErrorCode.REPLY_TIMEOUT);
                    messageInfo.setFinishTime(System.currentTimeMillis());

                    super.cacheMessageInfo(clientId, messageId, messageInfo);       // 修改消息缓存
                    commandCache.expire(-1, TimeUnit.MILLISECONDS);         // 删除命令缓存

                    log.info("接收消息返回超时 - {}", JSONUtil.toJsonStr(messageInfo));
                    return;
                }

                // 休眠等待
                Thread.sleep(500);
                log.info("等待消息返回 - 2 - clientId -> {}  messageId -> {} 剩余：{}s", clientId,  messageId, (messageInfo.getTimeoutTime() - System.currentTimeMillis())/1000);
            }
        }
        catch (Exception e){
            log.info("handlerCheck", e);
        }
    }

    // 查询机柜信息（回复）
    public MqttVO.PopupHoleVO replyMessage(String clientId, String messageId) throws SerialPortException {
        MqttVO.PopupHoleVO vo = new MqttVO.PopupHoleVO();
        vo.setMessageId(messageId);

        MessageInfo messageInfo = super.getMessageInfo(clientId, messageId);
        if(messageInfo == null){
            vo.setErrorCode(MqttVO.ErrorCode.MESSAGE_NOT_FOUND);
            return vo;
        }
        vo.setMessageInfo(messageInfo);

        if(StrUtil.isNotBlank(messageInfo.getReplyPayload())){
            PopupHoleReply popupHoleReply = new PopupHoleReply(Base64Decoder.decode(messageInfo.getReplyPayload()));
            vo.setPopupHoleReply(popupHoleReply);
            if(popupHoleReply.isSuccess()){
                vo.setSuccess(true);        // 最终结果成功
            }
            else{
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
