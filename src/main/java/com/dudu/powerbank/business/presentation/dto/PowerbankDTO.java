package com.dudu.powerbank.business.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;
@Data
public class PowerbankDTO {

    @Data
    public static class PowerbankCreateDTO {

        @NotBlank(message = "Serial number is required")
        @Pattern(regexp = "^[0-9]+$", message = "The serial number must be only digits")
        private String serialNumber;

        @NotNull(message = "Cabinet is required")
        private Long cabinetID;
    }

    @Data
    public static class PowerbankSummaryDTO {

        private Long id;

        private String serialNumber;

        private boolean state;

        private Long cabinetID;
    }

    @Data
    public static class PowerbankResponseDTO {

        private Long id;

        private boolean state;

        private String serialNumber;

        private List<RentDTO.RentSummaryDTO> rents;

        private CabinetDTO.CabinetSummaryDTO cabinet;
    }

}
