package com.dudu.powerbank.protocol.controller;

import com.dudu.powerbank.protocol.common.R;
import com.dudu.powerbank.protocol.dto.MqttDTO;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import com.dudu.powerbank.protocol.service.mqtt.*;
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


@RestController
@Slf4j
@AllArgsConstructor
@Tag(name = "MQTT控制命令")
@RequestMapping("/mqtt")
public class MqttController {
    private final CheckMqttService checkMqttService;
    private final PupupHoleMqttService pupupHoleMqttService;
    private final PupupSnMqttService pupupSnMqttService;
    private final UploadAllMqttService uploadAllMqttService;
    private final RebootMqttService rebootMqttService;
    private final LoadAdMqttService loadAdMqttService;


    @ApiOperationSupport(order = 10)
    @Operation(summary = "查询机柜（check）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-check.html#command-send")
    @RequestMapping(value = "send/check",  method = RequestMethod.GET)
    public R<MqttVO.CheckVO> sendCheck(@Validated @ParameterObject MqttDTO.SendCheckDTO dto) throws SerialPortException {
        MqttVO.CheckVO vo = checkMqttService.sendMessage(dto.getClientId(), dto.getMessageId(),  true);
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 11)
    @Operation(summary = "查询机柜（check_all）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-check.html#command-send")
    @RequestMapping(value = "send/check_all", method = RequestMethod.GET)
    public R<MqttVO.CheckVO> sendCheckAll(@Validated @ParameterObject MqttDTO.SendCheckDTO dto) throws SerialPortException {
        MqttVO.CheckVO vo = checkMqttService.sendMessage(dto.getClientId(), dto.getMessageId(),false);
        return R.ok(vo);
    }


    @ApiOperationSupport(order = 12)
    @Operation(summary = "查询机柜（设备回复）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-check.html#command-reply")
    @RequestMapping(value = "reply/check", method = RequestMethod.GET)
    public R<MqttVO.CheckVO> replyCheck(@Validated @ParameterObject MqttDTO.ReplyCheckDTO dto) throws SerialPortException {
        MqttVO.CheckVO vo = checkMqttService.replyMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 20)
    @Operation(summary = "仓位弹出（popup_hole）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-popup.html#command-send")
    @RequestMapping(value = "send/popup_hole",  method = RequestMethod.GET)
    public R<MqttVO.PopupHoleVO> sendPopupHole(@Validated @ParameterObject MqttDTO.SendPopupHoleDTO dto) throws SerialPortException {
        MqttVO.PopupHoleVO vo = pupupHoleMqttService.sendMessage(dto.getClientId(), dto.getMessageId(),  dto.getHole());
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 21)
    @Operation(summary = "仓位弹出（设备回复）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-popup.html#command-reply")
    @RequestMapping(value = "reply/popup_hole", method = RequestMethod.GET)
    public R<MqttVO.PopupHoleVO> replyPopupHole(@Validated @ParameterObject MqttDTO.ReplyPopupHoleDTO dto) throws SerialPortException {
        MqttVO.PopupHoleVO vo = pupupHoleMqttService.replyMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 30)
    @Operation(summary = "SN号弹出（popup_sn）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-popupsn.html#command-send")
    @RequestMapping(value = "send/popup_sn",  method = RequestMethod.GET)
    public R<MqttVO.PopupSnVO> sendPopupSn(@Validated @ParameterObject MqttDTO.SendPopupSnDTO dto) throws SerialPortException {
        MqttVO.PopupSnVO vo = pupupSnMqttService.sendMessage(dto.getClientId(), dto.getMessageId(),  dto.getSn());
        return R.ok(vo);
    }
    @ApiOperationSupport(order = 31)
    @Operation(summary = "SN号弹出（设备回复）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-popupsn.html#command-reply")
    @RequestMapping(value = "reply/popup_sn", method = RequestMethod.GET)
    public R<MqttVO.PopupSnVO> replyPopupSn(@Validated @ParameterObject MqttDTO.ReplyPopupSnDTO dto) throws SerialPortException {
        MqttVO.PopupSnVO vo = pupupSnMqttService.replyMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 40)
    @Operation(summary = "整机上报（upload_all）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-upload.html#command-send")
    @RequestMapping(value = "send/upload_all",  method = RequestMethod.GET)
    public R<MqttVO.UploadAllVO> sendUploadAll(@Validated @ParameterObject MqttDTO.SendUploadAllDTO dto) throws SerialPortException {
        MqttVO.UploadAllVO vo = uploadAllMqttService.sendMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }
    @ApiOperationSupport(order = 41)
    @Operation(summary = "整机上报（设备回复）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-upload.html#api-request")
    @RequestMapping(value = "reply/upload_all", method = RequestMethod.GET)
    public R<MqttVO.UploadAllVO> replyUploadAll(@Validated @ParameterObject MqttDTO.ReplyUploadAllDTO dto) throws SerialPortException {
        MqttVO.UploadAllVO vo = uploadAllMqttService.replyMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 50)
    @Operation(summary = "设备重启（reboot）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-reboot.html#command-send")
    @RequestMapping(value = "send/reboot",  method = RequestMethod.GET)
    public R<MqttVO.RebootVO> sendReboot(@Validated @ParameterObject MqttDTO.SendRebootDTO dto) throws SerialPortException {
        MqttVO.RebootVO vo = rebootMqttService.sendMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }
    @ApiOperationSupport(order = 51)
    @Operation(summary = "设备重启（设备回复）", description = "https://docs.volinks.com/powerbank-protocol-v1/guide/protocol-reboot.html#api-request")
    @RequestMapping(value = "reply/reboot", method = RequestMethod.GET)
    public R<MqttVO.RebootVO> replyReboot(@Validated @ParameterObject MqttDTO.ReplyRebootDTO dto) throws SerialPortException {
        MqttVO.RebootVO vo = rebootMqttService.replyMessage(dto.getClientId(), dto.getMessageId());
        return R.ok(vo);
    }

    @ApiOperationSupport(order = 60)
    @Operation(summary = "更新屏幕广告（load_ad）", description = "Trigger cabinet to update screen advertisements")
    @RequestMapping(value = "send/load_ad", method = RequestMethod.GET)
    public R<String> sendLoadAd(@Validated @ParameterObject MqttDTO.SendDTO dto) {
        loadAdMqttService.sendLoadAdCommand(dto.getClientId());
        return R.ok("Load ad command sent successfully");
    }

}
