package com.dudu.powerbank;

import cn.hutool.core.lang.Console;
import com.dudu.powerbank.protocol.utils.IpAddressUtil;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.List;

/**
 * Hello world!
 *
 */
@SpringBootApplication(exclude = {
        org.springframework.boot.autoconfigure.mail.MailSenderValidatorAutoConfiguration.class
})
@EnableAsync
public class PowerbankProtocolApp
{
    public static void main(String[] args )
    {
        SpringApplication.run(PowerbankProtocolApp.class);
    }

    /**
     * 项目启动输出访问地址
     */
    @Bean
    public ApplicationRunner applicationRunner(WebServerApplicationContext context) {

        return (ApplicationArguments args) -> {
            try {
                Console.log("---------------------------------------------------------------------\r\n");
                List<String> ipAddressList = IpAddressUtil.getAPIAddressOfStartUp(context);
                for(String ipAddress : ipAddressList){
                    Console.log("API                :   " + ipAddress);
                    Console.log("Swagger Document   :   " + ipAddress + "/doc.html");
                    Console.log("Swagger Document   :   " + ipAddress + "/swagger-ui/index.html");
                }
                // Console.log("Protocol Document  :   http://control.fullpowerkw.com:9010/powerbank-protocol-v1/en/guide/overview.html");
                Console.log("\r\n---------------------------------------------------------------------");
            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }
}
