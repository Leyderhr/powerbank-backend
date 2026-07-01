package com.dudu.powerbank.business.presentation.controller;


import com.dudu.powerbank.business.presentation.dto.RentDTO;
import com.dudu.powerbank.business.service.implementation.RentServiceImpl;
import com.dudu.powerbank.business.util.GlobalExceptionHandler;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Map;


@Slf4j
@Tag(name = "Rents")
@RestController
@AllArgsConstructor
@RequestMapping("business/rent")
public class RentController {


    private final RentServiceImpl rentServiceImpl;

    @PostMapping("/create_rent/{cabinetId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> createRent(@Valid @RequestBody RentDTO.RentCreateDTO rentDTO, @PathVariable String cabinetId,
                                        BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(rentServiceImpl.saveRent(rentDTO, cabinetId), HttpStatus.CREATED);
        }
        catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/update_rent/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public  ResponseEntity<?> updateRent(@Valid @RequestBody RentDTO.RentCreateDTO rentDTO, BindingResult bindingResult, @PathVariable Long id) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(rentServiceImpl.updateRent(rentDTO, id), HttpStatus.OK);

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

    @DeleteMapping("/delete_rent/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public  ResponseEntity<?> deleteRent(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(rentServiceImpl.deleteRent(id), HttpStatus.OK);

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

    @GetMapping("/findAll_rent")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> findAllRents() {

        try {
            return new ResponseEntity<>(rentServiceImpl.findAllByOrderByIdAsc(), HttpStatus.FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error> ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/findById_rent/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @rentServiceImpl.isRentOwner(#id, authentication.name))")
    public ResponseEntity<?> findRentById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(rentServiceImpl.findRentById(id), HttpStatus.FOUND);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error: ", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/salesman/rental-point/{rentalPointId}")
    @PreAuthorize("hasRole('SALESMAN')")
    public ResponseEntity<?> getRentsByRentalPoint(@PathVariable Long rentalPointId) {
        try {
            // Obtener username del contexto de seguridad
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();

            // Verificar que el salesman tenga acceso a este punto de venta
            if (!rentServiceImpl.canSalesmanAccessRentalPoint(username, rentalPointId)) {
                Map<String, String> error = new HashMap<>();
                error.put("Error", "Access denied to this rental point");
                return new ResponseEntity<>(error, HttpStatus.FORBIDDEN);
            }

            return new ResponseEntity<>(rentServiceImpl.findRentsByRentalPoint(rentalPointId), HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return GlobalExceptionHandler.getResponseEntity(ex);
    }

}
