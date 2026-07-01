package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.PricingConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPricingConfigRepository extends JpaRepository<PricingConfigEntity, Long> {

    List<PricingConfigEntity> findAllByOrderByIdAsc();

    List<PricingConfigEntity> findAllByIsActiveTrue();
}
