package com.dudu.powerbank.protocol.dto;


//import io.swagger.annotations.ApiModelProperty;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;



@Data
public class MqttDTO {
    @Data
    @Schema(description = "公用发送DTO")
    public static class SendDTO {
        @NotBlank
        @Schema(description = "客户端ID,设备IMEI号", requiredMode = Schema.RequiredMode.REQUIRED, example = "867329046664384")
        private String clientId;

        @NotBlank
        @Schema(description = "消息ID,调用方保证唯一", requiredMode = Schema.RequiredMode.REQUIRED, example = "l6blOSeJsEhTNSRXXX")
        private String messageId;
    }


    @Data
    @Schema(description = "公用回复DTO")
    public static class ReplyDTO {
        @NotBlank
        @Schema(description = "客户端ID,设备IMEI号", requiredMode = Schema.RequiredMode.REQUIRED, example = "867329046664384")
        private String clientId;

        @NotBlank
        @Schema(description = "消息ID,调用方保证唯一", requiredMode = Schema.RequiredMode.REQUIRED, example = "l6blOSeJsEhTNSRXXX")
        private String messageId;
    }

    @Data
    @Schema(description = "查询机柜（check）")
    public static class SendCheckDTO extends SendDTO {

    }

    @Data
    @Schema(description = "设备回复（设备回复）")
    public static class ReplyCheckDTO extends ReplyDTO {

    }

    @Data
    @Schema(description = "仓位弹出（popup_hole）")
    public static class SendPopupHoleDTO extends SendDTO {
        @NotNull
        @Schema(description = "仓位地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer hole;
    }

    @Data
    @Schema(description = "仓位弹出（设备回复）")
    public static class ReplyPopupHoleDTO extends ReplyDTO {

    }

    @Data
    @Schema(description = "SN号弹出（popup_sn）")
    public static class SendPopupSnDTO extends SendDTO {
        @NotBlank
        @Schema(description = "充电宝SN", requiredMode = Schema.RequiredMode.REQUIRED, example = "80029358")
        private String sn;

    }

    @Data
    @Schema(description = "SN号弹出（设备回复）")
    public static class ReplyPopupSnDTO extends ReplyDTO {}

    @Data
    @Schema(description = "整机上报（upload_all）")
    public static class SendUploadAllDTO extends SendDTO { }

    @Data
    @Schema(description = "整机上报（设备回复）")
    public static class ReplyUploadAllDTO extends ReplyDTO {}

    @Data
    @Schema(description = "设备重启（upload_all）")
    public static class SendRebootDTO extends SendDTO { }

    @Data
    @Schema(description = "设备重启（设备回复）")
    public static class ReplyRebootDTO extends ReplyDTO {}




}
