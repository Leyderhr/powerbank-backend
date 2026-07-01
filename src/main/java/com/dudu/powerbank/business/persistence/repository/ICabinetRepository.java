package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.CabinetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ICabinetRepository extends JpaRepository<CabinetEntity, Long> {

    List<CabinetEntity> findAllByOrderByIdAsc();

    Optional<CabinetEntity> findByImei(String imei);
}
