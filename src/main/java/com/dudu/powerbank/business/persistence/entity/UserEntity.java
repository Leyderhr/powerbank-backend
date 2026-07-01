package com.dudu.powerbank.business.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    @NotBlank(message = "Username is required")
    private String username;

    @Column(nullable = false)
    @NotBlank(message = "Password is required")
    @JsonIgnore  // nunca se serializa en respuestas
    private String password;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email is required")
    @Email
    private String email;

    @Column(nullable = false)
    @NotNull(message = "Status is required")
    private boolean status = false;

    @Column(name = "account_balance")
    @Min(value = 0, message = "Account balance must be at least 0")
    private Float accountBalance = 0f;

    @Column(name = "created_at")
    @NotNull(message = "The created date is required")
    private LocalDateTime createdAt;

    @Column(name = "last_rental_date")
    private LocalDate lastRentalDate;

    @Column(name = "total_rentals", nullable = false)
    private Integer totalRentals = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserType userType = UserType.NEW;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "user")
    private List<RentEntity> rents;

    @ManyToMany(fetch = FetchType.EAGER, targetEntity = RoleEntity.class)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<RoleEntity> roles;

    @ManyToOne
    @JoinColumn(name = "rental_point_id")
    private RentalPointEntity assignedRentalPoint;

    public void discountBalance(Float rentCost) {
        this.accountBalance -= rentCost;
    }

    public void addBalance(Float rentCost) {
        this.accountBalance += rentCost;
    }

    public void setUserType() {
        if (this.totalRentals > 0)
            this.userType = UserType.REGULAR;
    }

    public boolean hasRole(Role role) {
        return roles.stream()
                .anyMatch(r -> r.getName() == role);
    }

    public boolean isCustomer() {
        return hasRole(Role.USER);
    }

    public boolean isSalesman() {
        return hasRole(Role.SALESMAN);
    }

    public boolean isAdmin() {
        return hasRole(Role.ADMIN);
    }

    public boolean canRent() {
        return isCustomer() && accountBalance != null && accountBalance >= 0 && status;
    }
}