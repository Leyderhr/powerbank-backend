package com.dudu.powerbank.protocol.vo;

//import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RentboxClientVO {
    @Data
    public static class ConnectVO {
//        @ApiModelProperty(value = "页数")
        private String rentboxSN;

//        @ApiModelProperty(value = "页数")
        private String sign;
    }
}
