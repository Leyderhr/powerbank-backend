package com.dudu.powerbank.protocol.controller;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.business.service.implementation.RentServiceImpl;
import com.dudu.powerbank.protocol.common.R;
import com.dudu.powerbank.protocol.config.EMQXConfig;
import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import com.dudu.powerbank.protocol.iot.message.EMQXMessage;
import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortData;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
import com.dudu.powerbank.protocol.notify.NotifyMessage;
import com.dudu.powerbank.protocol.notify.event.OfflineEvent;
import com.dudu.powerbank.protocol.notify.event.OnlineEvent;
import com.dudu.powerbank.protocol.notify.message.*;
import com.dudu.powerbank.protocol.service.NotityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

//@Api(value = "/emqx", description = "提供用户相关的 Rest API")
@RestController
@AllArgsConstructor
@Slf4j
@Tag(name = "EMQX管理")
@RequestMapping("/emqx")
public class EMQXController {
    private final EMQXConfig emqxConfig;

    private final Environment env;

    private final RedisTemplate redisTemplate;

    private final NotityService notityService;

    @Autowired
    private RentServiceImpl rentService;


    @Operation(summary = "EMQX消息监听 / Escucha de mensajes EMQX", description = "https://docs.emqx.com/zh/emqx/latest/data-integration/rule-sql-events-and-fields.html#%E6%B6%88%E6%81%AF%E6%8A%95%E9%80%92%E4%BA%8B%E4%BB%B6-events-message-delivered")
    @RequestMapping(value = "/message", method = RequestMethod.POST)
    public R message(@RequestBody String body) throws Exception {
        log.debug("EMQX webhook received - body: {}", body);
        
        try {
            EMQXMessage message = JSONUtil.toBean(body, EMQXMessage.class);

            // 过滤非消息投递事件 Filtrar eventos de entrega sin mensajes
            if(!"message.publish".equals(message.getEvent())){
                log.debug("EMQX webhook filtered - event: {}, not message.publish", message.getEvent());
                return R.ok();
            }

        /**
         * /powerbank/867329042004825/user/get  服务器下发命令 Comandos emitidos por el servidor
         * /powerbank/867329042004825/user/update   设备上报命令 Comandos informados por el dispositivo
         */
        String[] topics = message.getTopic().split("/");
        String clientId = topics[2];
        String action = topics[topics.length - 1];

            // 过滤非设备上报消息 Filtrado de mensajes no informados por el dispositivo
            if(!ArrayUtil.containsAny(new String[]{"update"}, action)){
                log.debug("EMQX webhook filtered - clientId: {}, action: {}, not update", clientId, action);
                return R.ok();
            }

        // 解析消息  Analizar mensajes
        byte[] bytes = Base64Decoder.decode(message.getPayload());
        byte cmd = SerialPortData.checkCmd(bytes);

            // 查询机柜命令 Comandos de consulta（check）
            if(cmd == (byte) 0x10){
                log.info("EMQX check command received - clientId: {}, payload: {}", clientId, ProtocolV1Utils.formatPrettyBytes(bytes));
                
                // 修改本地缓存 Modificar la caché local
                Set<String> keys = redisTemplate.keys(getRedisKey(clientId, MessageInfo.Command.CHECK.name(), "*"));
                for(String key: keys){
                    String value = (String) redisTemplate.opsForValue().get(key);
                    if(StrUtil.isNotBlank(value) ){
                        continue;
                    }
                    Long ttl = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
                    redisTemplate.opsForValue().set(key, message.getPayload(), ttl, TimeUnit.MILLISECONDS);
                }
                
                // 回调通知
                CheckMessage checkMessage = new CheckMessage(bytes);
                notityService.notifyMessage(clientId, NotifyMessage.MessageType.MESSAGE_CHECK, checkMessage);
                log.debug("EMQX check command processed - clientId: {}, keysUpdated: {}", clientId, keys.size());
            }
            // 仓位弹出命令 Comandos de extraccion (popup)
            else if(cmd == (byte) 0x21){
                log.info("EMQX popup hole command received - clientId: {}, payload: {}", clientId, ProtocolV1Utils.formatPrettyBytes(bytes));
                
                // 修改本地缓存 Modificación de la caché local
                Set<String> keys = redisTemplate.keys(getRedisKey(clientId, MessageInfo.Command.POPUP_HOLE.name(), "*"));
                for(String key: keys){
                    String value = (String) redisTemplate.opsForValue().get(key);
                    if(StrUtil.isNotBlank(value)){
                        continue;
                    }
                    Long ttl = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
                    redisTemplate.opsForValue().set(key, message.getPayload(), ttl, TimeUnit.MILLISECONDS);
                }

                // 回调通知
                PopupHoleMessage popupHoleMessage = new PopupHoleMessage(bytes);
                notityService.notifyMessage(clientId, NotifyMessage.MessageType.MESSAGE_POPUP_HOLE, popupHoleMessage);
                log.debug("EMQX popup hole command processed - clientId: {}, keysUpdated: {}", clientId, keys.size());
            }
            // SN弹出命令 Comando extraccion de SN（pupup_sn）
            else if(cmd == (byte) 0x31){
                log.info("EMQX popup SN command received - clientId: {}, payload: {}", clientId, ProtocolV1Utils.formatPrettyBytes(bytes));
                
                // 修改本地缓存
                Set<String> keys = redisTemplate.keys(getRedisKey(clientId, MessageInfo.Command.POPUP_SN.name(), "*"));
                for(String key: keys){
                    String value = (String) redisTemplate.opsForValue().get(key);
                    if(StrUtil.isNotBlank(value)){
                        continue;
                    }
                    Long ttl = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
                    redisTemplate.opsForValue().set(key, message.getPayload(), ttl, TimeUnit.MILLISECONDS);
                }

                // 回调通知
                PopupSnMessage popupSnMessage = new PopupSnMessage(bytes);
                notityService.notifyMessage(clientId, NotifyMessage.MessageType.MESSAGE_POPUP_SN, popupSnMessage);
                log.debug("EMQX popup SN command processed - clientId: {}, keysUpdated: {}", clientId, keys.size());
            }
            // 充电宝归还 Devolución del powerbank
            else if(cmd == (byte) 0x40){
                ReturnMessage returnMessage = new ReturnMessage(bytes);
                log.info("Powerbank return received - clientId: {}, serial: {}, payload: {}", 
                    clientId, returnMessage.getPowerbankSn(), ProtocolV1Utils.formatPrettyBytes(bytes));
                
                notityService.notifyMessage(clientId, NotifyMessage.MessageType.MESSAGE_RETURN, returnMessage);

                try {
                    rentService.completeRent(topics[2], returnMessage.getPowerbankSn());
                    log.info("Powerbank return processed successfully - clientId: {}, serial: {}", 
                        clientId, returnMessage.getPowerbankSn());
                } catch (Exception e) {
                    log.error("Failed to process powerbank return - clientId: {}, serial: {}, error: {}", 
                        clientId, returnMessage.getPowerbankSn(), e.getMessage(), e);
                    throw e;
                }
            }

            log.debug("EMQX message processed - topic: {}, clientId: {}, cmd: 0x{}", 
                message.getTopic(), clientId, Integer.toHexString(cmd & 0xFF));
            return R.ok();
            
        } catch (Exception e) {
            log.error("EMQX webhook processing failed - body: {}, error: {}", body, e.getMessage(), e);
            throw e;
        }
    }


    @Operation(summary = "EMQX事件监听", description = "https://docs.emqx.com/zh/emqx/latest/data-integration/rule-sql-events-and-fields.html#%E5%AE%A2%E6%88%B7%E7%AB%AF%E8%BF%9E%E6%8E%A5%E6%88%90%E5%8A%9F%E4%BA%8B%E4%BB%B6-events-client-connected")
    @RequestMapping(value = "/event", method = RequestMethod.POST)
    public R event(@RequestBody String body) throws Exception {
        log.debug("EMQX event webhook received - body: {}", body);
        
        try {
            JSONObject data = JSONUtil.toBean(body, JSONObject.class);
        String clientId = data.getStr("clientid");
        String event = data.getStr("event");
        String clientHost = data.getStr("peername");
        String serverHost = data.getStr("sockname");

            // 过滤非上线、下线消息 Filtrar mensajes online/offline
            if(!ArrayUtil.containsAny(new String[]{ "client.disconnected", "client.connected"}, event)){
                log.debug("EMQX event filtered - clientId: {}, event: {}, not connection event", clientId, event);
                return R.ok();
            }

        /**
         * 设备在线 Dispositivo conectado
         {
             "username": "865860049546212",
             "timestamp": 1736239862573,
             "sockname": "172.22.125.95:1883",
             "receive_maximum": 32,
             "proto_ver": 4,
             "proto_name": "MQTT",
             "peername": "113.87.45.203:41070",
             "node": "emqx@127.0.0.1",
             "mountpoint": "undefined",
             "metadata": {
             "rule_id": "pbiot_event_dev_WH_D"
             },
             "keepalive": 60,
             "is_bridge": false,
             "expiry_interval": 0,
             "event": "client.connected",
             "connected_at": 1736239862573,
             "conn_props": {
             "User-Property": {
             }
             },
             "clientid": "865860049546212",
             "clean_start": true
             }
         */
            if("client.connected".equals(event)){
                log.info("Device connected - clientId: {}, clientHost: {}, serverHost: {}", 
                    clientId, clientHost, serverHost);
                
                // 回调通知
                OnlineEvent onlineEvent = new OnlineEvent();
                onlineEvent.setClientHost(clientHost);
                onlineEvent.setServerHost(serverHost);

                Long uploadTime = data.getLong("connected_at", 0L);
                notityService.notifyMessage(clientId, NotifyMessage.MessageType.EVENT_ONLINE, uploadTime,  onlineEvent);
            }

        /**
         *  设备离线
         {
             "username": "865860049546212",
             "timestamp": 1736236030463,
             "sockname": "172.22.125.95:1883",
             "reason": "normal",
             "proto_ver": 4,
             "proto_name": "MQTT",
             "peername": "113.87.45.203:40085",
             "node": "emqx@127.0.0.1",
             "metadata": {
             "rule_id": "pbiot_event_dev_WH_D"
             },
             "event": "client.disconnected",
             "disconnected_at": 1736236030463,
             "disconn_props": {
             "User-Property": {
             }
             },
             "clientid": "865860049546212"
         }
         */
            if("client.disconnected".equals(event)){
                String reason = data.getStr("reason");
                if("normal".equals(reason)) {
                    log.info("Device disconnected normally - clientId: {}, clientHost: {}, reason: {}", 
                        clientId, clientHost, reason);
                } else {
                    log.warn("Device disconnected unexpectedly - clientId: {}, clientHost: {}, reason: {}", 
                        clientId, clientHost, reason);
                }
                
                // 回调通知
                OfflineEvent offlineEvent = new OfflineEvent();
                offlineEvent.setClientHost(clientHost);
                offlineEvent.setServerHost(serverHost);
                offlineEvent.setReason(reason);

                Long uploadTime = data.getLong("disconnected_at", 0L);
                notityService.notifyMessage(clientId, NotifyMessage.MessageType.EVENT_OFFLINE, uploadTime,  offlineEvent);
            }

            return R.ok();
            
        } catch (Exception e) {
            log.error("EMQX event processing failed - body: {}, error: {}", body, e.getMessage(), e);
            throw e;
        }
    }

    private String getRedisKey(String clientId, String... args){
        String appName = env.getProperty("spring.application.name");
        String key = StrUtil.format("{}:{}", appName, clientId);
        if(args.length > 0){
            key += ":" + StrUtil.join(":", args);
        }
        return key;
    }
}
