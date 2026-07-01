package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.UserDTO;
import com.dudu.powerbank.business.service.implementation.UserServiceImpl;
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
@Tag(name = "Users")
@RequestMapping("business/user")
@RequiredArgsConstructor
public class UserController {

    private final UserServiceImpl userServiceImpl;

    @PostMapping("/create_user")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserDTO.UserCreateDTO userDTO) {
        return new ResponseEntity<>(userServiceImpl.saveUser(userDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update_user/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@Valid @RequestBody UserDTO.UserCreateDTO userDTO,
                                        @PathVariable Long id) {
        return ResponseEntity.ok(userServiceImpl.updateUser(userDTO, id));
    }

    @PutMapping("/updateAccountBalance_user/{id}/accountBalance")
    @PreAuthorize("hasRole('SALESMAN') or hasRole('ADMIN')")
    public ResponseEntity<?> updateAccountBalanceUser(@RequestParam Float accountBalance,
                                                      @PathVariable Long id) {
        return ResponseEntity.ok(userServiceImpl.updateUserAccountBalance(accountBalance, id));
    }

    @DeleteMapping("/delete_user/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        return ResponseEntity.ok(userServiceImpl.deleteUser(id));
    }

    @GetMapping("/findAll_user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findAllUsers() {
        return ResponseEntity.ok(userServiceImpl.findAllByOrderByIdAsc());
    }

    @GetMapping("findByID_user/{id}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and #id == authentication.principal.id)")
    public ResponseEntity<?> findUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userServiceImpl.findUserById(id));
    }
}