package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.PowerbankEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IPowerbankRepository extends JpaRepository<PowerbankEntity, Long> {
    List<PowerbankEntity> findAllByOrderByIdAsc();

    Optional<PowerbankEntity> findBySerialNumber(String serialNumber);
}