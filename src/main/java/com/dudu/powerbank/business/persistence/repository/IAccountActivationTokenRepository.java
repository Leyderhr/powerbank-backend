package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.AccountActivationTokenEntity;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface IAccountActivationTokenRepository extends JpaRepository<AccountActivationTokenEntity, Long> {

    Optional<AccountActivationTokenEntity> findByTokenAndUsedFalse(String token);

    Optional<AccountActivationTokenEntity> findByUserAndUsedFalse(UserEntity user);

    @Transactional
    @Modifying
    void deleteByExpiryDateBefore(LocalDateTime now);
}