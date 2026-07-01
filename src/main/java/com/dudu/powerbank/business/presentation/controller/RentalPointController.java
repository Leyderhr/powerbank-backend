package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.RentalPointDTO;
import com.dudu.powerbank.business.service.implementation.RentalPointServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "RentalPoints")
@RestController
@RequestMapping("business/rental-point")
@RequiredArgsConstructor
public class RentalPointController {

    private final RentalPointServiceImpl rentalPointService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRentalPoint(@Valid @RequestBody RentalPointDTO.RentalPointCreateDTO rentalPointDTO) {
        return new ResponseEntity<>(rentalPointService.saveRentalPoint(rentalPointDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRentalPoint(@Valid @RequestBody RentalPointDTO.RentalPointCreateDTO rentalPointDTO,
                                               @PathVariable Long id) {
        return ResponseEntity.ok(rentalPointService.updateRentalPoint(rentalPointDTO, id));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRentalPoint(@PathVariable Long id) {
        return ResponseEntity.ok(rentalPointService.deleteRentalPoint(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findAllRentalPoints() {
        return ResponseEntity.ok(rentalPointService.findAllByOrderByIdAsc());
    }

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findRentalPointById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalPointService.findRentalPointById(id));
    }

    @PostMapping("/assignSalesman")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignSalesmanToRentalPoint(@RequestParam Long rentalPointId,
                                                         @RequestParam Long salesmanId) {
        return ResponseEntity.ok(rentalPointService.assignSalesmanToRentalPoint(rentalPointId, salesmanId));
    }

    @PostMapping("/assignCabinet")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignCabinetToRentalPoint(@RequestParam Long rentalPointId,
                                                        @RequestParam Long cabinetId) {
        return ResponseEntity.ok(rentalPointService.assignCabinetToRentalPoint(rentalPointId, cabinetId));
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> getAvailableRentalPoints() {
        return ResponseEntity.ok(rentalPointService.getAvailableRentalPoints());
    }
}