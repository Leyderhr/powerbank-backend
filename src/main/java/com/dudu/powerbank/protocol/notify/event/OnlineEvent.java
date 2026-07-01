package com.dudu.powerbank.protocol.notify.event;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

// 仓位弹出
@Data
public class OnlineEvent {
    @Schema(description = "客户端连接地址和端口")
    private String clientHost;

    @Schema(description = "服务器连接地址和端口")
    private String serverHost;
}
