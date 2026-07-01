package com.dudu.powerbank.business.persistence.repository;

import com.dudu.powerbank.business.persistence.entity.CabinetEntity;
import com.dudu.powerbank.business.persistence.entity.RentEntity;
import com.dudu.powerbank.business.persistence.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IRentRepository extends JpaRepository<RentEntity, Long> {

    List<RentEntity> findAllByOrderByIdAsc();

    List<RentEntity> findByCabinetIn(List<CabinetEntity> cabinets);

    List<RentEntity> findByStateAndPowerbanks_SerialNumber(State state, String serialNumber);

}
