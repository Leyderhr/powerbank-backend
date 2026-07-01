package com.dudu.powerbank.business.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "rental_point")
public class RentalPointEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    // Ubicación geográfica
    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;

    // Horarios de trabajo
    @NotNull(message = "Opening time is required")
    private LocalTime openingTime;

    @NotNull(message = "Closing time is required")
    private LocalTime closingTime;

    // Días de operación (ej: "LUNES-SABADO")
    private String operatingDays;

    private String contactPhone;
    private String contactEmail;
    private String description;

    // Relaciones
    @OneToMany(mappedBy = "rentalPoint")
    private List<CabinetEntity> cabinets;

    @OneToMany(mappedBy = "assignedRentalPoint")
    private List<UserEntity> salesmen;

    // Métodos utilitarios
    public boolean isOpen() {
        LocalTime now = LocalTime.now();
        return !now.isBefore(openingTime) && !now.isAfter(closingTime);
    }
}
