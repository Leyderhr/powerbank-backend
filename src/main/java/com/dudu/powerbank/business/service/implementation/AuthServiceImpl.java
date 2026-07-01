package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import com.dudu.powerbank.business.presentation.dto.LoginDTO;
import com.dudu.powerbank.business.service.interfaces.IAuthService;
import com.dudu.powerbank.business.service.interfaces.IEmailService;
import com.dudu.powerbank.protocol.utils.IpAddressUtil;
import com.dudu.powerbank.security.jwt.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AuthServiceImpl implements IAuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private AccountActivationTokenServiceImpl activationTokenService;

    @Autowired
    private PasswordResetTokenServiceImpl passwordResetTokenService;

    @Autowired
    @Qualifier("emailServiceImpl")
    private IEmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private WebServerApplicationContext webServerAppContext;

    @Autowired
    private Environment environment;

    private String getBaseUrl() {
        List<String> apiAddresses = IpAddressUtil.getAPIAddressOfStartUp(webServerAppContext);
        if (apiAddresses != null && !apiAddresses.isEmpty()) {
            String baseUrl = apiAddresses.get(0);
            // Verificar si es HTTPS
            if (environment.getProperty("server.ssl.key-store") != null) {
                baseUrl = baseUrl.replace("http://", "https://");
            }
            return baseUrl;
        }
        return "http://localhost:9010/powerbank-protocol-v1";
    }


    @Override
    public LoginDTO.LoginResponseDTO login(LoginDTO.LoginRequestDTO loginDTO) {

        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginDTO.getUsername(),
                            loginDTO.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.createToken(authentication);

            log.info("Login successful for user {}", loginDTO.getUsername());

            return LoginDTO.LoginResponseDTO.builder()
                    .token(jwt)
                    .type("Bearer")
                    .username(authentication.getName())
                    .authorities(authentication.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toSet()))
                    .expiresIn(1800000L)
                    .build();

        } catch (BadCredentialsException e) {
            log.warn("Login failed for user: {} - Invalid credentials", loginDTO.getUsername());
            throw new BadCredentialsException("Invalid credentials or password");
        }
    }

    @Override
    public void logout() {
        SecurityContextHolder.clearContext();
        log.info("Logout successful");

    }

    // Métodos que reinician la contraseña cuando el usuario la olvidó y no se puede loguear
    // =================================================================================================================
    @Override
    @Transactional
    public void processForgotPassword(String email) {

        try{
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

            String token = passwordResetTokenService.createPasswordResetToken(user);

            emailService.sendPasswordResetEmail(email, user.getUsername(), token);

            log.info("Password reset token created for user {}", user.getUsername());

        } catch (UsernameNotFoundException e) {
            // Por seguridad, no revelamos si el email existe o no
            log.info("Password reset requested for non-existing email: {}", email);
        }


    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        passwordResetTokenService.resetPassword(token, newPassword);
    }
    //==================================================================================================================


    // Metodo que reinicia la contraseña cuando el usuario está logueado
    // =================================================================================================================
    @Override
    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword) {

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));

        if(!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("New password cannot be the same as current password");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("Password changed for user {}", user.getUsername());
    }

    @Override
    @Transactional
    public void activateAccount(String token) {
        activationTokenService.activateAccount(token);
        log.info("Account activation processed for token: {}", token.substring(0, 8) + "...");
    }

    @Override
    @Transactional
    public String createActivationToken(UserEntity user) {
        String token = activationTokenService.createActivationToken(user);
        String baseUrl = getBaseUrl();
        String activationLink = baseUrl + "/business/auth/activate-account?token=" + token;

        log.debug("Activation link generated: {}", activationLink);
        emailService.sendAccountActivationEmail(user.getEmail(), user.getUsername(), activationLink);

        log.info("Activation token created and email sent for user: {}", user.getUsername());
        return token;
    }
}
