package com.dudu.powerbank.protocol.service.mqtt;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.config.EMQXConfig;
import com.dudu.powerbank.protocol.config.MqttTaskConfig;
import com.dudu.powerbank.protocol.iot.EMQXApi;
import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.Message;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class MqttService {

    @Autowired
    private MqttPahoMessageHandler mqttOutboundHandler;

    @Autowired
    protected RedisTemplate redisTemplate;

    @Autowired
    protected EMQXApi emqxApi;

    @Autowired
    protected EMQXConfig emqxConfig;

    @Autowired
    Environment env;

    @Qualifier(MqttTaskConfig.MQTT_TASK_EXECUTOR)
    @Autowired
    protected ThreadPoolTaskExecutor mqttTaskThreadPool;

    public void sendToMqtt(String payload, String topic) {
        Message<String> message = MessageBuilder.withPayload(payload)
                .setHeader(MqttHeaders.TOPIC, topic)
                .build();
        mqttOutboundHandler.handleMessage(message);
    }


    protected String getRedisKey(String clientId, String... args){
        String appName = env.getProperty("spring.application.name");
        String key = StrUtil.format("{}:{}", appName, clientId);
        if(args.length > 0){
            key += ":" + StrUtil.join(":", args);
        }
        return key;
    }


    // 缓存发送消息（需要完善时间） Almacenar en caché los mensajes enviados (necesita tiempo para mejorar)
    protected void cacheMessageInfo(String clientId, String messageId, MessageInfo messageInfo) {
        String key = getRedisKey(clientId, "messageInfo", messageId);
        String value = JSONUtil.toJsonStr(messageInfo);

        Long ttl = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
        redisTemplate.opsForValue().set(key, value, MessageInfo.MESSAGE_INFO_CACHE_MS, TimeUnit.MILLISECONDS     );
    }


    // 查询缓存发送消息 Consultar los mensajes enviados en caché
    protected MessageInfo getMessageInfo(String clientId, String messageId) {
        String key = getRedisKey(clientId, "messageInfo", messageId);

        String value = (String) redisTemplate.opsForValue().get(key);
        if(StrUtil.isBlank(value)) return null;

        MessageInfo messageInfo = JSONUtil.toBean(value, MessageInfo.class);
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        if(ttl != null){
            messageInfo.setTtl(ttl);
        }
        return messageInfo;
    }
}
