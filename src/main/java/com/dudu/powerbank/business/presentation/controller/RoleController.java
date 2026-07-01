package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.RoleDTO;
import com.dudu.powerbank.business.presentation.dto.UserDTO;
import com.dudu.powerbank.business.service.implementation.RoleServiceImpl;
import com.dudu.powerbank.business.service.implementation.UserServiceImpl;
import com.dudu.powerbank.business.util.GlobalExceptionHandler;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
@RestController
@Tag(name = "Roles")
@RequestMapping("business/roles")
public class RoleController {

    @Autowired
    private RoleServiceImpl roleServiceImpl;

    @PostMapping("/create_role")
    public ResponseEntity<?> createRole(@Valid @RequestBody RoleDTO.RoleCreateDTO roleDTO, BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(fieldError ->
                    errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(roleServiceImpl.saveRole(roleDTO), HttpStatus.CREATED);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

    }

    @PutMapping("/udpate_role/{id}")
    public ResponseEntity<?> updateUser(@Valid @RequestBody RoleDTO.RoleCreateDTO roleDTO, BindingResult bindingResult, @PathVariable Long id) {

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error ->
                    errors.put(error.getField(), error.getDefaultMessage()));
            return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
        }

        try {
            return new ResponseEntity<>(roleServiceImpl.updateRole(roleDTO, id), HttpStatus.OK);

        } catch (IllegalArgumentException e){
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);

        } catch (RuntimeException e){
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);

        }

    }

    @DeleteMapping("/delete_role/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(roleServiceImpl.deleteRole(id), HttpStatus.OK);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.CONFLICT);
        }

    }

    @GetMapping("/findAll_role")
    public ResponseEntity<?> findAllRoles() {

        try {
            return new ResponseEntity<>(roleServiceImpl.findAllByOrderByIdAsc(), HttpStatus.FOUND);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @GetMapping("findByID_role/{id}")
    public ResponseEntity<?> findRoleById(@PathVariable Long id) {

        try {
            return new ResponseEntity<>(roleServiceImpl.findRoleById(id), HttpStatus.FOUND);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

    }

    @GetMapping("findByRoleName_role/")
    public ResponseEntity<?> findRoleByRoleName(@RequestParam("roleName") String roleName) {

        try {
            return new ResponseEntity<>(roleServiceImpl.findByName(roleName), HttpStatus.FOUND);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("Error", e.getMessage());
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }

    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return GlobalExceptionHandler.getResponseEntity(ex);
    }

}

