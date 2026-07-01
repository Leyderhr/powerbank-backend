package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.CabinetDTO;
import com.dudu.powerbank.business.service.implementation.CabinetServiceImpl;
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
@Tag(name = "Cabinets")
@RequestMapping("business/cabinet")
@RequiredArgsConstructor
public class CabinetController {

    private final CabinetServiceImpl cabinetService;

    @PostMapping("/create_cabinet")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCabinet(@Valid @RequestBody CabinetDTO.CabinetCreateDTO cabinetDTO) throws Exception {
        return new ResponseEntity<>(cabinetService.saveCabinet(cabinetDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update_cabinet/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCabinet(@Valid @RequestBody CabinetDTO.CabinetCreateDTO cabinetDTO,
                                           @PathVariable Long id) {
        return ResponseEntity.ok(cabinetService.updateCabinet(cabinetDTO, id));
    }

    @DeleteMapping("/delete_cabinet/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCabinet(@PathVariable Long id) {
        return ResponseEntity.ok(cabinetService.deleteCabinet(id));
    }

    @GetMapping("/findAll_cabinet")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findAllCabinets() {
        return ResponseEntity.ok(cabinetService.findAllByOrderByIdAsc());
    }

    @GetMapping("findByID_cabinet/{id}")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findCabinetById(@PathVariable Long id) {
        return ResponseEntity.ok(cabinetService.findCabinetById(id));
    }
}