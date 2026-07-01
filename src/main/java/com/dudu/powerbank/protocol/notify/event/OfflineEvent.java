package com.dudu.powerbank.protocol.notify.event;

import com.dudu.powerbank.protocol.iot.message.reply.CheckReply;
import com.dudu.powerbank.protocol.iot.message.reply.Control;
import com.dudu.powerbank.protocol.iot.message.serialport.SerialPortException;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

// 仓位弹出
@Data
public class OfflineEvent {
    /**
     * 	客户端连接断开原因：
     * normal：客户端主动断开
     * kicked：服务端踢出，通过 REST API
     * keepalive_timeout：keepalive 超时
     * not_authorized：认证失败，或者 acl_nomatch = disconnect 时没有权限的 Pub/Sub 会主动断开客户端
     * tcp_closed：对端关闭了网络连接
     * discarded: 另一个客户端使用相同的 ClientID 连接并设置 clean_start = true
     * takenover: 另一个客户端使用相同的 ClientID 连接并设置 clean_start = false
     * internal_error：畸形报文或其他未知错误
     */
    @Schema(description = "客户端连接断开原因 ")
    private String reason;

    @Schema(description = "客户端连接地址和端口")
    private String clientHost;

    @Schema(description = "服务器连接地址和端口")
    private String serverHost;
}
