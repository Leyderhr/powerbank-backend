package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.PowerbankEntity;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPowerbankRepository extends JpaRepository<PowerbankEntity, Long> {

    List<PowerbankEntity> findAllByOrderByIdAsc();

    PowerbankEntity findBySerialNumber(String serialNumber);
}
