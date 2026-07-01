package com.dudu.powerbank.business.presentation.dto;

import com.dudu.powerbank.business.persistence.entity.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoleDTO {

    @Data
    public static class RoleCreateDTO {

        @NotNull(message = "The rol name can't be empty")
        @Enumerated(EnumType.STRING)
        private Role name;

    }


    @Data
    public static class RoleResponseDTO {

        private Long id;

        private Role name;
    }
}
