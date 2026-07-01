package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.PromotionDTO;
import com.dudu.powerbank.business.service.implementation.PromotionServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "Promotions")
@RestController
@RequestMapping("business/promotion")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionServiceImpl promotionServiceImpl;

    @PostMapping("/create_promotion")
    public ResponseEntity<?> createPromotion(@Valid @RequestBody PromotionDTO.PromotionCreateDTO promotionDTO) {
        return new ResponseEntity<>(promotionServiceImpl.savePromotion(promotionDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update_promotion/{id}")
    public ResponseEntity<?> updatePromotion(@Valid @RequestBody PromotionDTO.PromotionCreateDTO promotionDTO,
                                             @PathVariable Long id) {
        return ResponseEntity.ok(promotionServiceImpl.updatePromotion(promotionDTO, id));
    }

    @DeleteMapping("/delete_promotion/{id}")
    public ResponseEntity<?> deletePromotion(@PathVariable Long id) {
        return ResponseEntity.ok(promotionServiceImpl.deletePromotion(id));
    }

    @GetMapping("/findAll_promotion")
    public ResponseEntity<?> findAllPromotions() {
        return ResponseEntity.ok(promotionServiceImpl.findAllByOrderByIdAsc());
    }

    @GetMapping("/findById_promotion/{id}")
    public ResponseEntity<?> findPromotionById(@PathVariable Long id) {
        return ResponseEntity.ok(promotionServiceImpl.findPromotionById(id));
    }
}