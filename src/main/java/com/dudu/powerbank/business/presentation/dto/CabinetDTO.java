package com.dudu.powerbank.business.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CabinetDTO {


    @Data
    public static class CabinetCreateDTO {

        @NotBlank(message = "IMEI is required")
        @Schema(description = "The Cabinet IMEI")
        private String imei;

        @NotBlank(message = "SimUUID is required")
        @Schema(description = "The Sim UUID")
        private String simUUID;

    }


    @Data
    public static class CabinetSummaryDTO {

        private Long id;

        private String imei;

        private boolean state;

        private Integer availableSlots;

        private String simUUID;

        private Integer cantHole;

        private boolean online;
    }

    @Data
    public static class CabinetResponseDTO {

        private Long id;

        private String imei;

        private boolean state;

        private Integer availableSlots;

        private String simUUID;

        private Integer cantHole;

        private boolean online;

        private List<PowerbankDTO.PowerbankSummaryDTO> powerbanksList;
    }

}
