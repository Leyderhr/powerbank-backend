package com.dudu.powerbank.business.presentation.controller;


import com.dudu.powerbank.business.presentation.dto.PricingConfigDTO;
import com.dudu.powerbank.business.service.implementation.PricingConfigServiceImpl;
import com.dudu.powerbank.business.util.GlobalExceptionHandler;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Tag(name = "Pricing Configs")
@RestController
@RequestMapping("business/pricingConfig")
public class PricingConfigController {


    @Autowired
    private PricingConfigServiceImpl pricingConfigServiceImpl;


    @PostMapping("/create_pricingConfig")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createPricingConfig(@Valid @RequestBody PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(pricingConfigServiceImpl.savePricingConfig(pricingConfigDTO), HttpStatus.CREATED);
        }
        catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/update_pricingConfig/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public  ResponseEntity<?> updatePricingConfig(@Valid @RequestBody PricingConfigDTO.PricingConfigCreateDTO pricingConfigDTO, BindingResult bindingResult, @PathVariable Long id) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(pricingConfigServiceImpl.updatePricingConfig(pricingConfigDTO, id), HttpStatus.OK);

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

    @DeleteMapping("/delete_pricingConfig/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public  ResponseEntity<?> deletePricingConfig(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(pricingConfigServiceImpl.deletePricingConfig(id), HttpStatus.OK);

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

    @GetMapping("/findAll_pricingConfig")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findAllPricingConfig() {

        try {
            return new ResponseEntity<>(pricingConfigServiceImpl.findAllByOrderByIdAsc(), HttpStatus.FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/findById_pricingConfig/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findPricingConfigById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(pricingConfigServiceImpl.findPricingConfigById(id), HttpStatus.FOUND);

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
