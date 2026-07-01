package com.dudu.powerbank.protocol.controller;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.config.EMQXConfig;
import com.dudu.powerbank.protocol.config.RentboxConfig;
import com.dudu.powerbank.protocol.dto.ConnectResponseDTO;
import com.dudu.powerbank.protocol.dto.RentboxClientDTO;
import com.dudu.powerbank.protocol.iot.ConnectInfo;
import com.dudu.powerbank.protocol.iot.ProtocolV1Utils;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.notify.NotifyMessage;
import com.dudu.powerbank.protocol.notify.message.UploadAllMessage;
import com.dudu.powerbank.protocol.service.NotityService;
import com.dudu.powerbank.protocol.service.RentboxClientService;
import com.dudu.powerbank.protocol.common.R;
//import io.swagger.annotations.ApiParam;
import com.dudu.powerbank.protocol.utils.MD5Generator;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@Slf4j
@Tag(name = "硬件协议管理 AUTHENTICATION")
@RequestMapping("/api/rentbox/client")
public class RentboxClientController {
    @Autowired
    RentboxClientService rentboxClientService;

    @Autowired
    HttpServletRequest request;

    @Autowired
    RentboxConfig rentboxConfig;

    @Autowired
    NotityService notityService;

    @Autowired
    private EMQXConfig emqxConfig;

    /**
     *  设备鉴权 (Authentication)
     http://192.168.10.6:9010/rentbox/client/connect?simUUID=1&simMobile=1&uuid=1&deviceId=1&sign=1
     connect?simUUID={simUUID}&simMobile={simMobile}&uuid={uuid}&deviceId={deviceId}&sign={sign}
     */
    @RequestMapping(value = "connect", method = RequestMethod.POST)
    public R<String> connect (
            @Validated RentboxClientDTO.ConnectDTO dto) throws IOException {
        //POST数据处理
        String hardware = "";
        String software = "";
        String body = "";
        if(request.getContentLength() > 0) {
            byte[] bytes = IoUtil.readBytes(request.getInputStream());
            body = new String(bytes, StandardCharsets.UTF_8);
            Map<String, String> params =  HttpUtil.decodeParamMap(body, StandardCharsets.UTF_8);
            hardware = MapUtil.getStr(params, "hardware", "");
            software = MapUtil.getStr(params, "software", "");
        }

        log.info("Solicitud de autenticación/请求鉴权 - url: {} - params: {} - body: {}", request.getRequestURL(),
                ToStringBuilder.reflectionToString(dto, ToStringStyle.MULTI_LINE_STYLE), body);

        ConnectInfo connectInfo = rentboxClientService.getConnectInfo(dto.getUuid());
        String data = connectInfo.getConnectStr();

        log.info("请求鉴权 - result: {}", R.ok(data));
        return R.ok(data);
    }


    /**
     * Endpoint de autenticación para dispositivos Volinks (GET)
     * Ejemplo: http://localhost:9010/powerbank-protocol-v1/api/rentbox/client/connect?simUUID=89882280666186447383
     * &simMobile=&uuid=864601069971398&deviceId=0&ssl=1&sign=abb43e06853b42e7d488e112bbbbe535
     */

    @GetMapping(value = "connect", produces = "application/json")
    public ConnectResponseDTO volinksConnect (
            @RequestParam (required = false) String simUUID,
            @RequestParam(required = false) String simMobile,
            @RequestParam String uuid,
            @RequestParam String deviceId,
            @RequestParam (required = false) String ssl,
            @RequestParam String sign) {

        ConnectResponseDTO connectResponseDTO;
        long timestamp = System.currentTimeMillis();

        log.info("Solicitud de autenticación Volinks - simUUID: {}, uuid: {}, deviceId: {}, sign: {}",
                simUUID, uuid, deviceId, sign);

        // Validar Firma
        String generatedSign = MD5Generator.generateSignature(deviceId, simMobile, simUUID, uuid);

        if(!generatedSign.equals(sign)) {
            log.warn("Firma inválida - Esperada {}, Recibida {}",generatedSign, sign);
            connectResponseDTO = new ConnectResponseDTO(400, 0, "", "Firma inválida/Invalid Signature", timestamp);
        }
        else {
            // Utilizar la clase ConnectInfo existente
            ConnectInfo connectInfo = new ConnectInfo();
            connectInfo.setClientId(uuid);
            connectInfo.setHost(emqxConfig.getMqttUrl().replace("tcp://", "").replace("ssl://", ""));
            connectInfo.setPort(emqxConfig.getMqttPort());
            connectInfo.setUserName(uuid);
            connectInfo.setPassword(uuid);
            connectInfo.setTime(System.currentTimeMillis());

            // Usar el metodo existente getConnectStr() para construir el data
            String data = connectInfo.getConnectStr();

            connectResponseDTO = new ConnectResponseDTO(200, 0, data, "OK", timestamp);
        }


        return connectResponseDTO;
    }

    /**
     * 初始化配置
     */
    @RequestMapping(value = "/config", method = RequestMethod.POST)
    public R<String> config(@Validated RentboxClientDTO.ConfigDTO dto, @RequestBody String body){
        log.info("获取柜机配置 - url: {} - params: {} - body: {}", request.getRequestURL(),
                ToStringBuilder.reflectionToString(dto, ToStringStyle.MULTI_LINE_STYLE), body);

        String data = JSONUtil.toJsonStr(rentboxConfig);

        log.info("获取柜机配置 - result: {}", R.ok(data));
        return R.ok(data);
    }

    /**
     * 归还充电宝
     */
    @RequestMapping(value = "/return", method = RequestMethod.GET)
    public R<String> _return(@Validated RentboxClientDTO.ReturnDTO dto){
        log.info("归还充电宝 - url: {} - params: {} - body: {}", request.getRequestURL(),
                ToStringBuilder.reflectionToString(dto, ToStringStyle.MULTI_LINE_STYLE));

        String data = JSONUtil.toJsonStr(rentboxConfig);

        log.info("归还充电宝 - result: {}", R.ok(data));
        return R.ok(data);
    }

    /**
     * 整机上报
     * @param dto
     * @return
     */
    @RequestMapping(value = "/upload", method = RequestMethod.POST)
    public R<String> upload(@Validated RentboxClientDTO.UploadDTO dto, @RequestBody byte[] body) throws SerialPortException {
        String hexs = ProtocolV1Utils.formatPrettyBytes(body);

        log.info("整机上报 - url: {} - params: {} - \r\nbody: {}", request.getRequestURL(),
                ToStringBuilder.reflectionToString(dto, ToStringStyle.MULTI_LINE_STYLE), hexs);

        log.info("整机上报 - result: {}", R.ok());

        UploadAllMessage uploadAllMessage = new UploadAllMessage(body);
        uploadAllMessage.setSingal(dto.getSignal());

        notityService.notifyMessage(dto.getRentboxSN(), NotifyMessage.MessageType.MESSAGE_UPLOAD_ALL, uploadAllMessage);

        return R.ok();
    }

    /**
     * 主控板升级
     * @return
     */
    @RequestMapping(value = "/version/main", method = RequestMethod.GET)
    public R<String> versionMain(){
        log.info("主控板升级 - url: {}", request.getRequestURL());

        String mainVersionStr = rentboxClientService.getMainVersionStr();

        log.info("主控板升级 - result: {}", R.ok(mainVersionStr));
        return R.ok(mainVersionStr);
    }

    /**
     * 控制板升级
     * @return
     */
    @RequestMapping(value = "/version/control", method = RequestMethod.GET)
    public R<String> versionControl(){
        log.info("控制板升级 - url: {}", request.getRequestURL());

        String controlVersionStr = rentboxClientService.getControlVersionStr();
        log.info("控制板升级 - result: {}", R.ok(controlVersionStr));
        return R.ok(controlVersionStr);
    }

}
