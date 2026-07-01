package com.dudu.powerbank.business.presentation.controller;


import com.dudu.powerbank.business.presentation.dto.PowerbankDTO;
import com.dudu.powerbank.business.service.implementation.PowerbankServiceImpl;
import com.dudu.powerbank.business.util.GlobalExceptionHandler;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;


@Slf4j
@RestController
@ControllerAdvice
@Tag(name = "Powerbanks")
@RequestMapping("/business/powerbank")
public class PowerbankController {


    @Autowired
    private PowerbankServiceImpl powerbankServiceImpl;

    @PostMapping("/create_powerbank")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createPowerBank(@Valid @RequestBody PowerbankDTO.PowerbankCreateDTO powerbankDTO, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(powerbankServiceImpl.savePowerbank(powerbankDTO), HttpStatus.CREATED);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/udpate_powerbank/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updatePowerBank(@Valid @RequestBody PowerbankDTO.PowerbankCreateDTO powerbankDTO, BindingResult bindingResult, @PathVariable Long id) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(powerbankServiceImpl.updatePowerBank(powerbankDTO, id), HttpStatus.OK);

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

    @DeleteMapping("/delete_powerbank/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deletePowerBank(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(powerbankServiceImpl.deletePowerBank(id), HttpStatus.OK);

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

    @GetMapping("/findAll_powerbank")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findAllPowerBanks() {

        try {
            return new ResponseEntity<>(powerbankServiceImpl.findAllPowerBanks(), HttpStatus.FOUND);

        }  catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error> ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("findByID_powerbank/{id}")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findPowerBankById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(powerbankServiceImpl.findPowerBankById(id), HttpStatus.FOUND);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
    }


    // Manejo de excepcion por si no se pasa un Long por los ID.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return GlobalExceptionHandler.getResponseEntity(ex);
    }
}
