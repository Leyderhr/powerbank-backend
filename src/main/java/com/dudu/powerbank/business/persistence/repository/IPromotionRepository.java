package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.PromotionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPromotionRepository extends JpaRepository<PromotionEntity, Long> {

    List<PromotionEntity> findAllByOrderByIdAsc();
}
