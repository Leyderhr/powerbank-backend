package com.dudu.powerbank.business.persistence.repository;


import com.dudu.powerbank.business.persistence.entity.UserEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IUserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    List<UserEntity> findAllByOrderByIdAsc();

    Optional<UserEntity> findByEmail(@NotBlank(message = "Email is required") @Email String email);
}
