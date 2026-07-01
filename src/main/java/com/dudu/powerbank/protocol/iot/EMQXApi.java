package com.dudu.powerbank.protocol.iot;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.config.EMQXConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Slf4j
public class EMQXApi {
    @Autowired
    EMQXConfig emqxConfig;

    public OnlineStatus getOnlineStatus(String clientId) {
        String url = StrUtil.format("{}/clients/{}", emqxConfig.getApiUrl(), clientId);
        HttpResponse response = HttpUtil.createGet(url)
                .basicAuth(emqxConfig.getApiUsername(), emqxConfig.getApiPassword())
                .execute();
        if(!response.isOk()){
            // getOnlineStatus Error - 404 - 867329046664384 - {"code":"CLIENTID_NOT_FOUND","message":"Client ID not found"}
            if(response.getStatus() == 404){
                return OnlineStatus.OFFLINE;
            }
            log.error("getOnlineStatus Error - {} - {} - {}", response.getStatus(),  clientId, response.body());
            return OnlineStatus.ERROR;
        }
        JSONObject data = JSONUtil.parseObj(response.body());
        boolean connected = data.getBool("connected", false);
        return connected ? OnlineStatus.ONLINE : OnlineStatus.OFFLINE;
    }

    public LinkedHashMap<String, OnlineStatus> getOnlineStatusList(String... clientIds) {
        LinkedHashMap<String, OnlineStatus> map = new LinkedHashMap<>();
        for(String item : clientIds){
            map.put(item, getOnlineStatus(item));
        }


        // https://docs.emqx.com/zh/emqx/v5.6/admin/api-docs.html#tag/Clients/paths/~1clients/get
        // EMQX5.6 以上版本支持批量查询，暂不实现
//        String url = StrUtil.format("{}/clients", emqxConfig.getApiUrl());
//        url += ("?page=1&limit=" + clientIds.length);
//
//        for(String clientId : clientIds){
//            url += ("&clientid=" + clientId);
//            break;
//        }
        // 863462069187621
//        HttpResponse response = HttpUtil.createGet(url)
//                .basicAuth(emqxConfig.getApiUsername(), emqxConfig.getApiPassword())
//                .execute();

        return map;
    }

    public ConnectInfo getConnectInfo(String clientId) {
        String url = StrUtil.format("{}/authentication/{}/users/{}",
                emqxConfig.getApiUrl(), emqxConfig.getAuthentication(), clientId);
        HttpResponse response = HttpUtil.createGet(url)
                .basicAuth(emqxConfig.getApiUsername(), emqxConfig.getApiPassword())
                .execute();

        // MQTT默认密码/Contraseña predeterminada：MD5("产品名字&客户端/Nombre del producto y clienteID")
        String password = StrUtil.format("{}&{}", emqxConfig.getProductKey(), clientId);
        password = SecureUtil.md5(password);

        if(!response.isOk()){
            String body = response.body();
            JSONObject data = JSONUtil.parseObj(body);
            String code = data.getStr("code");

            // 创建新客户端账号 Creando una nueva cuenta de cliente
            if("NOT_FOUND".equals(code)){
                url = StrUtil.format("{}/authentication/{}/users",
                        emqxConfig.getApiUrl(), emqxConfig.getAuthentication());

                String postBody = new JSONObject().putOpt("user_id", clientId).putOpt("password", password).toString();
                response = HttpUtil.createPost(url)
                        .basicAuth(emqxConfig.getApiUsername(), emqxConfig.getApiPassword())
                        .body(postBody)
                        .execute();
                log.info("EXQX创建新设备/Crear un nuevo dispositivo - clientId:{}", clientId);
                if(!response.isOk()){
                    throw new RuntimeException("EXQX创建设备失败/Error al crear el dispositivo -- "  + response.getStatus() + " -- " + response.body());
                }
            }
            else{
                throw new RuntimeException("EXQX获取设备信息失败/Error al obtener la información del dispositivo -- "  + response.getStatus() + " -- " + response.body());
            }
        }

        //获取新的账号，密码 Obtener una nueva cuenta y contraseña
        ConnectInfo iotDeviceConfig = new ConnectInfo();
        iotDeviceConfig.setProductKey(emqxConfig.getProductKey());
        iotDeviceConfig.setClientId(clientId);
        iotDeviceConfig.setHost(emqxConfig.getMqttUrl().replace("tcp://", "").replace("ssl://", ""));
//        iotDeviceConfig.setHost(emqxConfig.getMqttUrl());
        iotDeviceConfig.setPort(emqxConfig.getMqttPort());
        iotDeviceConfig.setUserName(clientId);
        iotDeviceConfig.setPassword(password);
        return iotDeviceConfig;
    }

    public HttpResponse sendMessage(String clientId, String topic, byte[] bytes, int qos){
        String base64 = Base64.encode(bytes);
        String postData = new JSONObject()
                .putOpt("payload_encoding", "base64")
                .putOpt("topic", topic)
                .putOpt("qos", qos)
                .putOpt("clientid", clientId)
                .putOpt("payload", base64)
                .putOpt("properties", MapUtil.empty())
                .putOpt("retain", false)
                .toString();
        String url = StrUtil.format("{}/publish", emqxConfig.getApiUrl());
        HttpResponse response = HttpUtil.createPost(url)
                .body(postData)
                .basicAuth(emqxConfig.getApiUsername(), emqxConfig.getApiPassword())
                .execute();
        return response;
    }

    public HttpResponse sendMessage(String clientId, String topic, String message, int qos){
        return sendMessage(clientId, topic, message.getBytes(), qos);
    }




}
