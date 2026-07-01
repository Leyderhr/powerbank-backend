package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.PromotionDTO;
import com.dudu.powerbank.business.presentation.dto.RentDTO;
import com.dudu.powerbank.business.service.implementation.PromotionServiceImpl;
import com.dudu.powerbank.business.service.implementation.RentServiceImpl;
import com.dudu.powerbank.business.util.GlobalExceptionHandler;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Tag(name = "Promotions")
@RestController
@RequestMapping("business/promotion")
public class PromotionController {

    @Autowired
    PromotionServiceImpl promotionServiceImpl;

    @PostMapping("/create_promotion")
    public ResponseEntity<?> createPromotion(@Valid @RequestBody PromotionDTO.PromotionCreateDTO promotionDTO, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(promotionServiceImpl.savePromotion(promotionDTO), HttpStatus.CREATED);
        }
        catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/update_promotion/{id}")
    public  ResponseEntity<?> updatePromotion(@Valid @RequestBody PromotionDTO.PromotionCreateDTO promotionDTO, BindingResult bindingResult, @PathVariable Long id) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(promotionServiceImpl.updatePromotion(promotionDTO, id), HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/delete_promotion/{id}")
    public  ResponseEntity<?> deletePromotion(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(promotionServiceImpl.deletePromotion(id), HttpStatus.OK);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.CONFLICT);
        }
    }

    @GetMapping("/findAll_promotion")
    public ResponseEntity<?> findAllPromotions() {

        try {
            return new ResponseEntity<>(promotionServiceImpl.findAllByOrderByIdAsc(), HttpStatus.FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error> ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/findById_promotion/{id}")
    public ResponseEntity<?> findPromotionById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(promotionServiceImpl.findPromotionById(id), HttpStatus.FOUND);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return GlobalExceptionHandler.getResponseEntity(ex);
    }
}
