package com.dudu.powerbank.protocol.dto;


//import io.swagger.annotations.ApiParam;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
public class RentboxClientDTO {
    @Data
    public static class ConnectDTO {
//        @ApiParam(example = "aaa", readOnly = true)
        private String simUUID;
        private String simMobile;

        @NotBlank
        private String uuid;
        @NotNull
        private Long deviceId;
        @NotBlank
        private String sign;
    }

    @Data
    public static class ConfigDTO {
        @NotBlank
        private String rentboxSN;
        @NotBlank
        private String sign;
    }

    @Data
    public static class ReturnDTO {
        @NotBlank
        private String rentboxSN;
        @NotBlank
        private String singleSN;
        @NotNull
        private Integer hole;
        @NotBlank
        private String sign;
    }

    @Data
    public static class UploadDTO {
        @NotBlank
        private String rentboxSN;
        @NotBlank
        private String signal;
        @NotBlank
        private String sign;
    }


}
