package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.AccountActivationTokenEntity;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.persistence.repository.IAccountActivationTokenRepository;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountActivationTokenServiceImpl {

    private final IAccountActivationTokenRepository tokenRepository;
    private final IUserRepository userRepository;

    @Transactional
    public String createActivationToken(UserEntity user) {
        // Invalidar tokens previos no usados
        tokenRepository.findByUserAndUsedFalse(user).ifPresent(token -> {
            token.setUsed(true);
            tokenRepository.save(token);
        });

        // Crear nuevo token
        String tokenValue = UUID.randomUUID().toString();
        AccountActivationTokenEntity token = AccountActivationTokenEntity.builder()
                .token(tokenValue)
                .user(user)
                .expiryDate(LocalDateTime.now().plusHours(24))
                .used(false)
                .build();

        tokenRepository.save(token);
        log.debug("Created activation token for user ID: {}", user.getId());

        return tokenValue;
    }

    @Transactional
    public void activateAccount(String token) {
        AccountActivationTokenEntity activationToken = tokenRepository.findByTokenAndUsedFalse(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired activation token"));

        if (!activationToken.isValid()) {
            throw new IllegalArgumentException("Token has expired or already used");
        }

        UserEntity user = activationToken.getUser();
        user.setStatus(true);
        userRepository.save(user);

        activationToken.setUsed(true);
        tokenRepository.save(activationToken);

        log.info("Account activated successfully for user: {}", user.getUsername());
    }

    @Scheduled(cron = "0 0 3 * * ?") // Ejecutar cada día a las 3 AM
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(1);
        tokenRepository.deleteByExpiryDateBefore(cutoff);
        log.debug("Cleaned up expired activation tokens");
    }
}