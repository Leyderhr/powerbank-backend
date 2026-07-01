package com.dudu.powerbank.business.persistence.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "rent")
public class RentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Enumerated(EnumType.STRING)
    @NotNull(message = "State is required")
    private State state; //ACTIVE, COMPLETED, CANCELED

    // Se calcula automáticamente (expectedEndTime - startTime)
    @Column(name = "total_cost")
    @NotNull(message = "Total cost is required")
    @Min(value = 0, message = "Cost per hour must be at least 0")
    private float totalCost;

    @NotNull(message = "Start time is required")
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "start_time", updatable = false)
    private LocalDateTime startTime = LocalDateTime.now();

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "expected_end_time")
    @NotNull(message = "Expected end time is required")
    private LocalDateTime expectedEndTime;

    @Column(name = "promotion_applied")
    private Boolean promotionApplied = false;

    @ManyToOne(optional = false)
    @NotNull(message = "User is required")
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private UserEntity user;

    @ManyToOne(optional = false)
    @NotNull(message = "Cabinet is required")
    @JoinColumn(name = "cabinet_id", referencedColumnName = "id", nullable = false)
    private CabinetEntity cabinet;

    @ManyToMany
    @JoinTable(
            name = "rent_powerbank",
            joinColumns = @JoinColumn(name = "rent_id"),
            inverseJoinColumns = @JoinColumn(name = "powerbank_id")
    )
    private List<PowerbankEntity> powerbanks;

    @ManyToOne
    @JoinColumn(name = "pricing_config_id")
    private PricingConfigEntity pricingConfig;

    @OneToOne(mappedBy = "rent", cascade = CascadeType.ALL)
    private AppliedPromotionEntity appliedPromotion;

}
