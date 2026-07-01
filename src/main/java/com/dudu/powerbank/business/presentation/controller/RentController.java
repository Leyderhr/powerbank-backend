package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.RentDTO;
import com.dudu.powerbank.business.service.implementation.RentServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Tag(name = "Rents")
@RestController
@RequiredArgsConstructor
@RequestMapping("business/rent")
public class RentController {

    private final RentServiceImpl rentServiceImpl;

    @PostMapping("/create_rent/{cabinetId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public CompletableFuture<ResponseEntity<?>> createRent(
            @Valid @RequestBody RentDTO.RentCreateDTO rentDTO,
            @PathVariable String cabinetId) {

        return rentServiceImpl.saveRentAsync(rentDTO, cabinetId)
                .handle((rent, ex) -> {
                    if (ex != null) {
                        log.error("Rent creation failed", ex);
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("error", ex.getMessage()));
                    } else {
                        return ResponseEntity.status(HttpStatus.CREATED).body(rent);
                    }
                });
    }

    @PutMapping("/update_rent/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRent(@Valid @RequestBody RentDTO.RentCreateDTO rentDTO,
                                        @PathVariable Long id) {
        return ResponseEntity.ok(rentServiceImpl.updateRent(rentDTO, id));
    }

    @DeleteMapping("/delete_rent/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteRent(@PathVariable Long id) {
        return ResponseEntity.ok(rentServiceImpl.deleteRent(id));
    }

    @GetMapping("/findAll_rent")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findAllRents() {
        return ResponseEntity.ok(rentServiceImpl.findAllByOrderByIdAsc());
    }

    @GetMapping("/findById_rent/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @rentServiceImpl.isRentOwner(#id, authentication.name))")
    public ResponseEntity<?> findRentById(@PathVariable Long id) {
        return ResponseEntity.ok(rentServiceImpl.findRentById(id));
    }

    @GetMapping("/salesman/rental-point/{rentalPointId}")
    @PreAuthorize("hasRole('SALESMAN')")
    public ResponseEntity<?> getRentsByRentalPoint(@PathVariable Long rentalPointId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        if (!rentServiceImpl.canSalesmanAccessRentalPoint(username, rentalPointId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied to this rental point"));
        }
        return ResponseEntity.ok(rentServiceImpl.findRentsByRentalPoint(rentalPointId));
    }
}