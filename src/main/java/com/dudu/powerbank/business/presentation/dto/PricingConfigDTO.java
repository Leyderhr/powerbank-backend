package com.dudu.powerbank.business.presentation.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PricingConfigDTO {

    @Data
    public static class PricingConfigCreateDTO{

        @NotNull(message = "Name is required")
        private String name;

        @NotNull(message = "Cost per hour is required")
        private Float costPerHour;

        @NotNull(message = "Active status is required")
        private Boolean isActive;

        private Float lateReturnPenaltyRate;

    }

    @Data
    public static class PricingConfigResponseDTO{

        private Long id;

        private String name;

        private Float costPerHour;

        private Boolean isActive;

        private Float lateReturnPenaltyRate;

        private LocalDateTime createdAt;
    }
}
