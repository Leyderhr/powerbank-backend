package com.dudu.powerbank.business.persistence.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "promotion_rule")
public class PromotionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotNull(message = "Name is required")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull(message = "Promotion type is required")
    private PromotionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_user_type", nullable = false)
    @NotNull(message = "Target user type is required")
    private UserType targetUserType;

    @Column(name = "discount_value")
    private Float discountValue; // Para descuentos: 0.15 para 15% o 5.0 para $5 fijos

    @Column(name = "free_minutes")
    private Integer freeMinutes;

    @Column(name = "bonus_credit")
    private Float bonusCredit;

    @Column(name = "applicable_days")
    private String applicableDays; // "MONDAY-FRIDAY", "WEEKEND", "ALL"

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "min_balance_required")
    private Float minBalanceRequired = 0.0f;

    @Column(name = "max_uses_per_user")
    private Integer maxUsesPerUser;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "is_active", nullable = false)
    @NotNull(message = "Active status is required")
    private Boolean isActive = true;

    @Column(name = "description")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (isActive == null) {
            isActive = true;
        }
    }
}
