package com.dudu.powerbank.business.presentation.dto;

import com.dudu.powerbank.business.persistence.entity.PromotionType;
import com.dudu.powerbank.business.persistence.entity.UserType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class PromotionDTO {

    @Data
    public static class PromotionCreateDTO{

        @NotNull(message = "Name is required")
        private String name;

        @NotNull(message = "Promotion type is required")
        private PromotionType type;

        @NotNull(message = "Target user type is required")
        private UserType targetUserType;

        private Float discountValue;

        private Integer freeMinutes;

        private Float bonusCredit;

        private String applicableDays;

        private String startTime;

        private String endTime;

        private Float minBalanceRequired;

        private Integer maxUsesPerUser;

        private LocalDateTime startDate;

        private LocalDateTime endDate;

        private Boolean isActive;

        private String description;

    }


    @Data
    public static class PromotionResponseDTO{

        private Long id;

        private String name;

        private PromotionType type;

        private UserType targetUserType;

        private Float discountValue;

        private Integer freeMinutes;

        private Float bonusCredit;

        private String applicableDays;

        private LocalTime startTime;

        private LocalTime endTime;

        private Float minBalanceRequired;

        private Integer maxUsesPerUser;

        private LocalDateTime startDate;

        private LocalDateTime endDate;

        private Boolean isActive;

        private String description;

        private LocalDateTime createdAt;
    }

}
