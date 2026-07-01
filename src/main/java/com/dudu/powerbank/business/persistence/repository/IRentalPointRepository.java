package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.RentalPointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IRentalPointRepository extends JpaRepository<RentalPointEntity, Long> {
    List<RentalPointEntity> findAllByOrderByIdAsc();
    Optional<RentalPointEntity> findByName(String name);
    List<RentalPointEntity> findBySalesmenId(Long salesmanId);
}