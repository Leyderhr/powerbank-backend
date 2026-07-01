package com.dudu.powerbank.business.presentation.dto;

import com.dudu.powerbank.business.persistence.entity.State;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RentDTO{


    @Data
    public static class RentCreateDTO {

        @NotNull(message = "Cant hours is required")
        @Schema(description = "Cant hours of the rent")
        private int cantHours;

        @NotNull(message = "Powerbank id is required")
        @Schema(description = "The powerbank id")
        private int cantPowerbank;

    }

    @Data
    public static class RentSummaryDTO {

        private Long id;

        private State state;

        private float costPerHour;

        private float totalCost;

        private LocalDateTime startTime;

        private LocalDateTime endTime;

        private LocalDateTime expectedEndTime;
    }

    @Data
    public static class RentResponseDTO {

        private Long id;

        private State state;

        private float totalCost;

        private LocalDateTime startTime;

        private LocalDateTime endTime;

        private LocalDateTime expectedEndTime;

        private PricingConfigDTO.PricingConfigResponseDTO pricingConfig;

        private UserDTO.UserSummaryDTO user;

        private List<PowerbankDTO.PowerbankSummaryDTO> powerbank;

        private Boolean promotionApplied;

        private AppliedPromotionDTO.AppliedPromotionSummaryDTO appliedPromotion;
    }

}
