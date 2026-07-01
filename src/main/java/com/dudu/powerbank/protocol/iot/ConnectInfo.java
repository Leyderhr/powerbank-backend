package com.dudu.powerbank.protocol.iot;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

@Data
public class ConnectInfo {
    private String clientId;

    private String productKey = "powerbank";

    private String host;

    private Integer port;

    public String userName;

    public String password;

    private Long time = System.currentTimeMillis();

    public String getConnectStr(){
        String[] arrStr = new String[]{
                clientId,
                productKey,
                host,
                String.valueOf(port),
                userName,
                password,
                String.valueOf(time)
        };

        String data = StringUtils.join(arrStr, ",");
        return data;
    }
}
