package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.AdvertisementDTO;
import com.dudu.powerbank.business.service.implementation.AdvertisementServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Advertisement Management")
@RequestMapping("business/advertisement")
public class AdvertisementManagementController {

    private final AdvertisementServiceImpl advertisementService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createAdvertisement(@Valid @RequestBody AdvertisementDTO.AdvertisementCreateDTO dto) {
        return new ResponseEntity<>(advertisementService.saveAdvertisement(dto), HttpStatus.CREATED);
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateAdvertisement(@Valid @RequestBody AdvertisementDTO.AdvertisementCreateDTO dto,
                                                 @PathVariable Long id) {
        return ResponseEntity.ok(advertisementService.updateAdvertisement(dto, id));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteAdvertisement(@PathVariable Long id) {
        return ResponseEntity.ok(advertisementService.deleteAdvertisement(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALESMAN')")
    public ResponseEntity<?> findAllAdvertisements() {
        return ResponseEntity.ok(advertisementService.findAllAdvertisements());
    }

    @GetMapping("/findAllActive")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALESMAN')")
    public ResponseEntity<?> findAllActiveAdvertisements() {
        return ResponseEntity.ok(advertisementService.findAllActiveAdvertisements());
    }

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SALESMAN')")
    public ResponseEntity<?> findAdvertisementById(@PathVariable Long id) {
        return ResponseEntity.ok(advertisementService.findAdvertisementById(id));
    }
}