package com.dudu.powerbank.protocol.service;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.config.NotifyConfig;
import com.dudu.powerbank.protocol.notify.NotifyMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Slf4j
public class NotityService {
    @Autowired
    private NotifyConfig notifyConfig;


    @Autowired
    @Qualifier("NotityTaskExecutor")
    private ThreadPoolTaskExecutor notityTaskExecutor;

    //  后期放入队列，排队处理  Poner en la cola más tarde y procesar en orden
    public void notifyMessage (String clientId, NotifyMessage.MessageType type, Long uploadTime, Object data) {
        NotifyMessage message = new NotifyMessage();
        message.setClientId(clientId);
        message.setMessageType(type);
        message.setMessageId(IdUtil.nanoId());
        message.setData(data);
        message.setNotifyTime(uploadTime == null ? System.currentTimeMillis() : uploadTime);
        message.setUploadTime(System.currentTimeMillis());

        List<NotifyConfig.Notify> notifyList = notifyConfig.getEnabledNotifyList();
        for(NotifyConfig.Notify notify : notifyList){
            notityTaskExecutor.execute(()-> {
                String body = JSONUtil.toJsonStr(message);
                try {
                    HttpResponse httpResponse = HttpUtil.createPost(notify.getUrl())
                            .body(body)
                            .timeout(notify.getTimeout().intValue())
                            .execute();

                    log.info("ok: {} url: {} - status:{} - {} ",httpResponse.isOk(),
                            notify.getUrl(), httpResponse.getStatus(), httpResponse.body());

                }catch (Exception e){
                    log.warn("{} {}", JSONUtil.toJsonStr(notify), body);
                    log.warn("notifyMessage error: " + e.toString(), e);

                }
            });
        }
    }

    //  后期放入队列，排队处理 Más adelante poner en la cola, procesar en orden
    public void notifyMessage (String clientId, NotifyMessage.MessageType type, Object data) {
        notifyMessage(clientId, type, null, data);
    }


}
