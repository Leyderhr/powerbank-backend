package com.dudu.powerbank.protocol.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.dudu.powerbank.protocol.config.RentboxConfig;
import com.dudu.powerbank.protocol.iot.ConnectInfo;
import com.dudu.powerbank.protocol.iot.EMQXApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;


@Service
@Slf4j
public class RentboxClientService {

    @Autowired
    EMQXApi emqxApi;

    @Autowired
    RentboxConfig rentboxConfig;

    @Autowired
    Environment env;

    public ConnectInfo getConnectInfo (String clientId) {
        ConnectInfo connectInfo = emqxApi.getConnectInfo(clientId);
        return connectInfo;
    }

    public String getMainVersionStr(){
        String fileName = env.getProperty("rentbox.version.main.fileName");
        String fileSize = env.getProperty("rentbox.version.main.fileSize");
        String fileUrl = env.getProperty("rentbox.version.main.url");

        String data = StrUtil.format("{},{},{}", fileName, fileSize, fileUrl);
        return data;
    }

    public String getControlVersionStr(){
        String fileName = env.getProperty("rentbox.version.control.fileName");
        String fileSize = env.getProperty("rentbox.version.control.fileSize");
        String fileUrl = env.getProperty("rentbox.version.control.url");

        String data = StrUtil.format("{},{},{}", fileName, fileSize, fileUrl);
        return data;
    }

//    public RentboxConfig getRentboxConfig (String clientId) {
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.putOpt("dRotationRefer", "15")
//                .putOpt("dReturnLocked", "0")
//                .putOpt("dHeadConfig", "43")
//                .putOpt("dRotationNumber", "4")
//                .putOpt("dRotationEnable", "1")
//                .putOpt("dMotorEnable", "1")
//                .putOpt("dAreaConfig", "4");
//        return jsonObject;
//    }

}
