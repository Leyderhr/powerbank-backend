package com.dudu.powerbank.business.presentation.dto;

import com.dudu.powerbank.business.persistence.entity.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class UserDTO {

    @Data
    public static class UserCreateDTO {

        @NotBlank(message = "Username name is required")
        @Schema(description = "This is the username of the user")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;

        @NotBlank(message = "Email is required")
        @Schema(description = "This is the email of the user. Must be unique in the database")
        private String email;

        private Set<String> roles;

    }

    @Data
    public static class UserSummaryDTO {

        private Long id;

        private String username;

        private String password;

        private String email;

        private boolean status;

        private Float accountBalance;

        private Integer totalRentals;

        private LocalDateTime createdAt;

    }

    @Data
    public static class UserResponseDTO {

        private Long id;

        private String username;

        private String password;

        private String email;

        private UserType userType;

        private boolean status;

        private Float accountBalance;

        private Integer totalRentals;

        private LocalDateTime createdAt;

        private LocalDate lastRentalDate;

        private List<RentDTO.RentSummaryDTO> rents;

        private Set<String> roles;
    }

    @Data
    public static class UserUpdateBalanceDTO {

        @NotNull(message = "The user id is required")
        private Long id;

        @NotNull(message = "The account balance is required")
        private Float accountBalance;
    }

}
