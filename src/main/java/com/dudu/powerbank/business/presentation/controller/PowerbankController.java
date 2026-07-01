package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.PowerbankDTO;
import com.dudu.powerbank.business.service.implementation.PowerbankServiceImpl;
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
@Tag(name = "Powerbanks")
@RequestMapping("/business/powerbank")
@RequiredArgsConstructor
public class PowerbankController {

    private final PowerbankServiceImpl powerbankServiceImpl;

    @PostMapping("/create_powerbank")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createPowerBank(@Valid @RequestBody PowerbankDTO.PowerbankCreateDTO powerbankDTO) {
        return new ResponseEntity<>(powerbankServiceImpl.savePowerbank(powerbankDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update_powerbank/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updatePowerBank(@Valid @RequestBody PowerbankDTO.PowerbankCreateDTO powerbankDTO,
                                             @PathVariable Long id) {
        return ResponseEntity.ok(powerbankServiceImpl.updatePowerBank(powerbankDTO, id));
    }

    @DeleteMapping("/delete_powerbank/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deletePowerBank(@PathVariable Long id) {
        return ResponseEntity.ok(powerbankServiceImpl.deletePowerBank(id));
    }

    @GetMapping("/findAll_powerbank")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findAllPowerBanks() {
        return ResponseEntity.ok(powerbankServiceImpl.findAllPowerBanks());
    }

    @GetMapping("findByID_powerbank/{id}")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findPowerBankById(@PathVariable Long id) {
        return ResponseEntity.ok(powerbankServiceImpl.findPowerBankById(id));
    }
}