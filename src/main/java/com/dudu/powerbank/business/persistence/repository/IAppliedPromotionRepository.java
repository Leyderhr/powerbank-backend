package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.AppliedPromotionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IAppliedPromotionRepository extends JpaRepository<AppliedPromotionEntity, Long> {

    List<AppliedPromotionEntity> findAllByOrderByIdAsc();
}
