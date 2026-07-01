package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.AdvertisementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IAdvertisementRepository extends JpaRepository<AdvertisementEntity, Long> {
    List<AdvertisementEntity> findByActiveTrueOrderByWeightDesc();
}
