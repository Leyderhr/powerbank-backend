package com.dudu.powerbank.business.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "applied_promotion")
public class AppliedPromotionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private UserEntity user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "promotion_rule_id", nullable = false)
    @NotNull(message = "Promotion rule is required")
    private PromotionEntity promotionRule;

    @OneToOne(optional = false)
    @JoinColumn(name = "rent_id", nullable = false)
    @NotNull(message = "Rent is required")
    private RentEntity rent;

    @Column(name = "applied_date", nullable = false)
    @NotNull(message = "Applied date is required")
    private LocalDateTime appliedDate;

    @Column(name = "discount_amount")
    private Float discountAmount = 0.0f;

    @Column(name = "free_minutes_used")
    private Integer freeMinutesUsed = 0;

    @Column(name = "bonus_credit_given")
    private Float bonusCreditGiven = 0.0f;

    @Column(name = "original_cost")
    private Float originalCost;

    @Column(name = "final_cost")
    private Float finalCost;

    @PrePersist
    protected void onCreate() {
        if (appliedDate == null) {
            appliedDate = LocalDateTime.now();
        }
    }

    public AppliedPromotionEntity(UserEntity user, PromotionEntity promotionRule, RentEntity rent, LocalDateTime appliedDate) {
        this.user = user;
        this.promotionRule = promotionRule;
        this.rent = rent;
        this.appliedDate = appliedDate;
    }
}
