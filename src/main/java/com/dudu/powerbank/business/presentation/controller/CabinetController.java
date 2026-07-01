package com.dudu.powerbank.business.presentation.controller;


import com.dudu.powerbank.business.presentation.dto.CabinetDTO;
import com.dudu.powerbank.business.service.implementation.CabinetServiceImpl;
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
@RestController
@Tag(name = "Cabinets")
@RequestMapping("business/cabinet")
public class CabinetController {

    @Autowired
    private CabinetServiceImpl cabinetService;

    @PostMapping("/create_cabinet")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCabinet(@Valid @RequestBody CabinetDTO.CabinetCreateDTO cabinetDTO, BindingResult bindingResult) throws Exception {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(cabinetService.saveCabinet(cabinetDTO), HttpStatus.CREATED);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/update_cabinet/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCabinet(@Valid @RequestBody CabinetDTO.CabinetCreateDTO cabinetDTO,BindingResult bindingResult, @PathVariable Long id) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(cabinetService.updateCabinet(cabinetDTO, id), HttpStatus.OK);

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

    @DeleteMapping("/delete_cabinet/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCabinet(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(cabinetService.deleteCabinet(id), HttpStatus.OK);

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

    @GetMapping("/findAll_cabinet")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findAllCabinets() {

        try {
            return new ResponseEntity<>(cabinetService.findAllByOrderByIdAsc(), HttpStatus.FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error> ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("findByID_cabinet/{id}")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findCabinetById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(cabinetService.findCabinetById(id), HttpStatus.FOUND);

        } catch (Exception e) {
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
