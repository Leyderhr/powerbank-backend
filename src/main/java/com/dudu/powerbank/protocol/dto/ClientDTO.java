package com.dudu.powerbank.protocol.dto;


//import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;



import java.util.Arrays;
import java.util.List;


@Data
public class ClientDTO {
    @Data
    @Schema(description = "查询网络状态")
    public static class GetOnlineStatusDTO {
        @NotBlank
        @Schema(description = "客户端ID,设备IMEI号", requiredMode = Schema.RequiredMode.REQUIRED, example = "867329046664384")
        private String clientId;
    }


    @Data
    @Schema(description = "查询网络状态(批量)")
    public static class GetOnlineStatusListDTO {
        @NotNull
        @Schema(description = "客户端ID,设备IMEI号", requiredMode = Schema.RequiredMode.REQUIRED, example = "867329046664384,1111111046664381")
        private String[] clientIdArr;

    }



}
