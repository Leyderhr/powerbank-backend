package com.dudu.powerbank.business.presentation.controller;

import com.dudu.powerbank.business.presentation.dto.ForgotPasswordDTO;
import com.dudu.powerbank.business.presentation.dto.LoginDTO;
import com.dudu.powerbank.business.presentation.dto.ResetPasswordDTO;
import com.dudu.powerbank.business.service.implementation.AuthServiceImpl;
import com.dudu.powerbank.business.service.implementation.EmailServiceImpl;
import com.dudu.powerbank.business.service.interfaces.IEmailService;
import com.dudu.powerbank.security.jwt.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("business/auth")
@Tag(name = "Authentication", description = "Endpoints para autenticación y manejo de tokens")
public class AuthController {

    private final AuthServiceImpl authService;
    private final IEmailService emailService;




    @Operation(summary = "Login de usuario", description = "Autentica un usuario y retorna un token JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login exitoso"),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO.LoginRequestDTO loginRequest) {
        log.info("Login attempt - username: {}", loginRequest.getUsername());
        
        try {
            LoginDTO.LoginResponseDTO response = authService.login(loginRequest);
            log.info("Login successful - username: {}, roles: {}", 
                loginRequest.getUsername(), response.getAuthorities());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.warn("Login failed - username: {}, reason: {}", 
                loginRequest.getUsername(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("Error: ", "Invalid credentials"));
        }
    }

    @PostMapping("/test-email")
    public ResponseEntity<?> testEmail() {
        emailService.sendWelcomeEmail("leyderhr5@gmail.com", "leyderhr");
        return ResponseEntity.ok(Map.of("Message", "Test email sent successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        authService.logout();
        return ResponseEntity.ok(Map.of("Message: ", "Logged out successfully"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordDTO request) {
        log.info("Password reset requested - email: {}", request.getEmail());
        
        try {
            authService.processForgotPassword(request.getEmail());
            log.info("Password reset email sent - email: {}", request.getEmail());

            // Siempre devolver el mismo mensaje por seguridad
            Map<String, String> response = new HashMap<>();
            response.put("Message", "If an account exists with this email, you will receive reset instructions within a few minutes.");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Password reset processing failed - email: {}, error: {}", 
                request.getEmail(), e.getMessage(), e);
            // Aún así devolver el mismo mensaje para no revelar información
            return ResponseEntity.ok(Map.of(
                    "Message: ", "If an account exists with this email, you will receive reset instructions within a few minutes."
            ));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordDTO request) {
        log.info("Password reset attempt - token: [REDACTED]");
        
        try {
            // Validar que las contraseñas coincidan
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                log.warn("Password reset failed - passwords do not match");
                return ResponseEntity.badRequest()
                        .body(Map.of("Error", "Passwords do not match"));
            }

            authService.resetPassword(request.getToken(), request.getNewPassword());
            log.info("Password reset successful - token: [REDACTED]");

            return ResponseEntity.ok(Map.of(
                    "Message", "Password has been reset successfully. You can now login with your new password."
            ));

        } catch (IllegalArgumentException e) {
            log.warn("Password reset failed - invalid token: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid or expired token"));
        } catch (Exception e) {
            log.error("Password reset error - error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Error", "An error occurred while resetting password"));
        }
    }

    @PostMapping("/change-password")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ResetPasswordDTO request) {

        try {
            // Extraer username del token JWT (asumiendo que tienes un metodo para esto)
            String token = authHeader.substring(7); // Remover "Bearer "
            // Necesitarías inyectar JwtUtils para extraer el username
            //String username = jwtUtils.extractUsername(Base64.de);

            // Por ahora, usaremos un endpoint protegido que obtiene el usuario del contexto de seguridad
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                    .body(Map.of("Message: ", "Change password endpoint to be implemented"));

        } catch (Exception e) {
            log.error("Error changing password", e);
            return ResponseEntity.badRequest()
                    .body(Map.of("Error: ", "Failed to change password"));
        }
    }

    @GetMapping("/validate-token/{token}")
    public ResponseEntity<?> validateResetToken(@PathVariable String token) {
        try {
            // Este endpoint sería usado por el frontend para validar si un token es válido
            // antes de mostrar el formulario de reset de contraseña
            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "message", "Token is valid"
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                    "valid", false,
                    "message", "Token is invalid or expired"
            ));
        }
    }

    @GetMapping("/activate-account")
    public ResponseEntity<?> activateAccount(@RequestParam String token) {
        log.info("Account activation attempt - token: [REDACTED]");
        
        try {
            authService.activateAccount(token);
            log.info("Account activation successful - token: [REDACTED]");
            
            return ResponseEntity.ok(Map.of(
                    "Message: ", "Account activated successfully! You can now login."
            ));
            
        } catch (IllegalArgumentException e) {
            log.warn("Account activation failed - invalid token: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("Error", "Invalid or expired activation token"));
        } catch (Exception e) {
            log.error("Account activation error - error: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Error", "An error occurred while activating account"));
        }
    }
}