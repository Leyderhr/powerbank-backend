package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.PricingConfigDTO;
import com.dudu.powerbank.business.service.implementation.PricingConfigServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "Pricing Configs")
@RestController
@RequestMapping("business/pricingConfig")
@RequiredArgsConstructor
public class PricingConfigController {

    private final PricingConfigServiceImpl pricingConfigServiceImpl;

    @PostMapping("/create_pricingConfig")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createPricingConfig(@Valid @RequestBody PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO) {
        return new ResponseEntity<>(pricingConfigServiceImpl.savePricingConfig(pricingConfigDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update_pricingConfig/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updatePricingConfig(@Valid @RequestBody PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO,
                                                 @PathVariable Long id) {
        return ResponseEntity.ok(pricingConfigServiceImpl.updatePricingConfig(pricingConfigDTO, id));
    }

    @DeleteMapping("/delete_pricingConfig/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deletePricingConfig(@PathVariable Long id) {
        return ResponseEntity.ok(pricingConfigServiceImpl.deletePricingConfig(id));
    }

    @GetMapping("/findAll_pricingConfig")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findAllPricingConfig() {
        return ResponseEntity.ok(pricingConfigServiceImpl.findAllByOrderByIdAsc());
    }

    @GetMapping("/findById_pricingConfig/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findPricingConfigById(@PathVariable Long id) {
        return ResponseEntity.ok(pricingConfigServiceImpl.findPricingConfigById(id));
    }
}