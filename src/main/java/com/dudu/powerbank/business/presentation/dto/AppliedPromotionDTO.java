package com.dudu.powerbank.business.presentation.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppliedPromotionDTO {


    @Data
    public static class AppliedPromotionCreateDTO {

        @NotNull(message = "User id is required")
        private Long user;

        @NotNull(message = "Promotion rule is required")
        private Long promotionRule;

        @NotNull(message = "Rent is required")
        private Long rent;

        @NotNull(message = "Applied date is required")
        private LocalDateTime appliedDate;

        private Float discountAmount = 0.0f;

        private Integer freeMinutesUsed = 0;

        private Float bonusCreditGiven = 0.0f;

        private Float originalCost;

        private Float finalCost;
    }

    @Data
    public static class AppliedPromotionSummaryDTO {

        private LocalDateTime appliedDate;

        private PromotionDTO.PromotionResponseDTO promotion;
    }

    @Data
    public static class AppliedPromotionResponseDTO {

        private Long id;

        private UserDTO.UserSummaryDTO user;

        private RentDTO.RentResponseDTO rent;

        private PromotionDTO.PromotionResponseDTO promotion;

        private LocalDateTime appliedDate;

        private Float discountAmount = 0.0f;

        private Integer freeMinutesUsed = 0;

        private Float bonusCreditGiven = 0.0f;

        private Float originalCost;

        private Float finalCost;

    }
}
