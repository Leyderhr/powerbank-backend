package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.Role;
import com.dudu.powerbank.business.persistence.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IRoleRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByName(Role roleName);

    Optional<RoleEntity>findAllByOrderByIdAsc();
}
