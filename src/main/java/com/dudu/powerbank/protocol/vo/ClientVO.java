package com.dudu.powerbank.protocol.vo;

import com.dudu.powerbank.protocol.iot.OnlineStatus;
import com.dudu.powerbank.protocol.iot.message.MessageInfo;
import com.dudu.powerbank.protocol.iot.message.reply.CheckReply;
import com.dudu.powerbank.protocol.iot.message.reply.PopupHoleReply;
import com.dudu.powerbank.protocol.iot.message.reply.PopupSnReply;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;




@Service
@Slf4j
public class ClientVO {
    @AllArgsConstructor
    @Data
    public static class OnlineStatusVO {
        @Schema(description = "客户端ID,设备IMEI号", example = "867329046664384")
        private String clientId;

        @Schema(description = "网络状态", example = "ONLINE")
        private OnlineStatus onlineStatus;
    }
}
