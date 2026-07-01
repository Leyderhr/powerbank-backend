package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.RoleDTO;
import com.dudu.powerbank.business.service.implementation.RoleServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Tag(name = "Roles")
@RequestMapping("business/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleServiceImpl roleServiceImpl;

    @PostMapping("/create_role")
    public ResponseEntity<?> createRole(@Valid @RequestBody RoleDTO.RoleCreateDTO roleDTO) {
        return new ResponseEntity<>(roleServiceImpl.saveRole(roleDTO), HttpStatus.CREATED);
    }

    @PutMapping("/update_role/{id}")
    public ResponseEntity<?> updateUser(@Valid @RequestBody RoleDTO.RoleCreateDTO roleDTO,
                                        @PathVariable Long id) {
        return ResponseEntity.ok(roleServiceImpl.updateRole(roleDTO, id));
    }

    @DeleteMapping("/delete_role/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Long id) {
        return ResponseEntity.ok(roleServiceImpl.deleteRole(id));
    }

    @GetMapping("/findAll_role")
    public ResponseEntity<?> findAllRoles() {
        return ResponseEntity.ok(roleServiceImpl.findAllByOrderByIdAsc());
    }

    @GetMapping("findByID_role/{id}")
    public ResponseEntity<?> findRoleById(@PathVariable Long id) {
        return ResponseEntity.ok(roleServiceImpl.findRoleById(id));
    }

    @GetMapping("findByRoleName_role/")
    public ResponseEntity<?> findRoleByRoleName(@RequestParam("roleName") String roleName) {
        return ResponseEntity.ok(roleServiceImpl.findByName(roleName));
    }
}