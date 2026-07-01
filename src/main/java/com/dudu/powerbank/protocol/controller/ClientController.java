package com.dudu.powerbank.protocol.controller;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ArrayUtil;
import com.dudu.powerbank.protocol.common.R;
import com.dudu.powerbank.protocol.dto.ClientDTO;
import com.dudu.powerbank.protocol.dto.MqttDTO;
import com.dudu.powerbank.protocol.iot.EMQXApi;
import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.service.mqtt.CheckMqttService;
import com.dudu.powerbank.protocol.service.mqtt.PupupHoleMqttService;
import com.dudu.powerbank.protocol.service.mqtt.PupupSnMqttService;
import com.dudu.powerbank.protocol.vo.ClientVO;
import com.dudu.powerbank.protocol.vo.MqttVO;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@RestController
@Slf4j
@AllArgsConstructor
@Tag(name = "客户端管理 Gestión de dispositivos clientes")
@RequestMapping("/mqtt/client")
public class ClientController {
    private final EMQXApi emqxApi;


    @ApiOperationSupport(order = 10)
    @Operation(summary = "查询网络状态")
    @RequestMapping(value = "getOnlineStatus",  method = RequestMethod.GET)
    public R<ClientVO.OnlineStatusVO> getOnlineStatus(@Validated @ParameterObject ClientDTO.GetOnlineStatusDTO dto) {
        OnlineStatus onlineStatus = emqxApi.getOnlineStatus(dto.getClientId());

        ClientVO.OnlineStatusVO vo = new ClientVO.OnlineStatusVO(dto.getClientId(),onlineStatus);
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 11)
    @Operation(summary = "查询网络状态(批量)")
    @RequestMapping(value = "getOnlineStatusList", method = RequestMethod.GET)
    public  R<List<ClientVO.OnlineStatusVO>> getOnlineStatusList(@Validated @ParameterObject ClientDTO.GetOnlineStatusListDTO dto){

        Map<String, OnlineStatus> data = emqxApi.getOnlineStatusList(dto.getClientIdArr());

        List<ClientVO.OnlineStatusVO> vo = new ArrayList<>();
        for(Map.Entry<String, OnlineStatus> entry : data.entrySet()) {
            vo.add(new ClientVO.OnlineStatusVO(entry.getKey(), entry.getValue()));
        }
        return R.ok(vo);
    }
}
