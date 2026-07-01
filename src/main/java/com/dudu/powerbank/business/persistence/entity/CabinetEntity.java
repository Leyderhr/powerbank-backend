package com.dudu.powerbank.business.persistence.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "cabinet")
public class CabinetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "IMEI is required")
    @Column(nullable = false, unique = true)
    private String imei;

    // El estado se establece automáticamente al crear al gabinete
    private boolean state; //True= Available (DISPONIBLE) FALSE= FULL (RENTADO/LLENO)

    // Los slots disponibles se establecen automáticamnete al crear al gabinete
    @Column(name = "available_slots")
    private Integer availableSlots;

    @NotBlank(message = "SimUUID is required")
    @Column(name = "sim_uuid", nullable = false, unique = true)
    private String simUUID;

    // La cantidad de huecos se establece automáticamnete al crear al gabinete
    @Column(name = "cant_hole")
    private Integer cantHole;

    // La propiedad online se establece automáticamnete al crear al gabinete
    private boolean online;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "cabinet")
    private List<PowerbankEntity> powerbanksList;

    @ManyToOne
    @JoinColumn(name = "rental_point_id")
    private RentalPointEntity rentalPoint;
}
