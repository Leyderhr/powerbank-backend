package com.dudu.powerbank.protocol.utils;

import cn.hutool.core.util.StrUtil;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class IpAddressUtil {
    /**
     * 获取项目启动的IP地址
     * 注: 仅限springboot项目
     **/
    public static List<String> getIpAddressOfStartUp(WebServerApplicationContext context) {
        List<String> addressList = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            for (NetworkInterface networkInterface : Collections.list(interfaces)) {
                Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                for (InetAddress inetAddress : Collections.list(inetAddresses)) {
                    if (!inetAddress.isLoopbackAddress() && inetAddress.isSiteLocalAddress()) {
                        String address = StrUtil.utf8Str(inetAddress.getHostAddress());
                        int port = context.getWebServer().getPort();
                        String ipAddress = StrUtil.format("http://{}:{}", address, port);
                        addressList.add(ipAddress);
                    }
                }
            }
            return addressList;
        } catch (SocketException e) {
            e.printStackTrace();
            return addressList;
        }
    }

    /**
     * 获取项目接口地址
     * 注: 仅限springboot项目
     **/
    public static List<String> getAPIAddressOfStartUp(WebServerApplicationContext context) {
        List<String> addressList = getIpAddressOfStartUp(context);
        Environment env = context.getEnvironment();
        String path = env.getProperty("server.servlet.context-path");
        if(StrUtil.isBlank(path)){
            return addressList;
        }

        addressList = addressList.stream().map(item -> item + path).toList();
        return addressList;
    }
}
