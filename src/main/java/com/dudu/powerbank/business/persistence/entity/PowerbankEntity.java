package com.dudu.powerbank.business.persistence.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
@Table(name = "powerbank")
public class PowerbankEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "State is required")
    private boolean state; //true=AVAILABLE false=RENTED

    @NotBlank(message = "Serial number is required")
    @Column(name = "serial_number", nullable = false, unique = true)
    @Pattern(regexp = "^[0-9]+$", message = "The serial number must be only digits")
    private String serialNumber;

    @ManyToMany(mappedBy = "powerbanks")
    private List<RentEntity> rents;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cabinet_id", referencedColumnName = "id", nullable = false)
    private CabinetEntity cabinet;
}
