package com.dudu.powerbank.protocol.controller;

import cn.hutool.json.JSONUtil;
import com.dudu.powerbank.protocol.vo.ResEmqxMessageVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


import java.util.Enumeration;

@RestController
@RequestMapping("/notify")
@Tag(name = "数据回调 Data Callback")
@AllArgsConstructor
@Slf4j
public class NotifyController {

    private final HttpServletRequest request;

    @RequestMapping(value = "/test/iot", method = RequestMethod.POST)
    public void testIot(@RequestBody String body) {
        try {
            ResEmqxMessageVO messageVO = JSONUtil.toBean(body, ResEmqxMessageVO.class);
            final String messageType = messageVO.getMessageType();

            switch (messageType) {
                case "MESSAGE_RETURN":
                    log.info("进入充电宝归还回调: {},{}", "MESSAGE_RETURN", messageType);
                    log.info("MESSAGE_RETURN: {}", messageVO.getData());
                    break;
                case "MESSAGE_CHECK":
                case "MESSAGE_CHECK_ALL":
                case "MESSAGE_UPLOAD_ALL":
                    log.info("进入整机上报回调: {},{}", "MESSAGE_UPLOAD_ALL", messageType);
                    log.info("MESSAGE_UPLOAD_ALL: {}", messageVO.getData());
                    break;
                case "MESSAGE_POPUP_HOLE":
                    log.info("进入孔位弹宝回调: {},{}", "MESSAGE_POPUP_HOLE", messageType);
                    log.info("MESSAGE_POPUP_HOLE: {}", messageVO.getData());
                    break;
                case "MESSAGE_POPUP_SN":
                    log.info("进入SN弹宝回调: {},{}", "MESSAGE_POPUP_SN", messageType);
                    log.info("MESSAGE_POPUP_SN: {}", messageVO.getData());
                    break;
                case "EVENT_ONLINE":
                    log.info("进入上线回调: {},{}", "EVENT_ONLINE", messageType);
                    log.info("EVENT_ONLINE: {}", messageVO.getData());
                    break;
                case "EVENT_OFFLINE":
                    log.info("进入下线回调: {},{}", "EVENT_OFFLINE", messageType);
                    log.info("EVENT_OFFLINE: {}", messageVO.getData());
                    break;
                default:
                    throw new IllegalArgumentException("Unknown message type: " + messageType);
            }

            log.info("Async task submitted for: {}", messageType);

        } catch (Exception e) {
            log.error("Message processing failed: {}", body, e);
            throw e;
        }
    }
}
