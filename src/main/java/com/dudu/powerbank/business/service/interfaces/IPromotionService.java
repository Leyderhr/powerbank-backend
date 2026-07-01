package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.persistence.entity.PromotionEntity;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.persistence.entity.UserType;
import com.dudu.powerbank.business.presentation.dto.CabinetDTO;
import com.dudu.powerbank.business.presentation.dto.PromotionDTO;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IPromotionService {

    PromotionDTO.PromotionResponseDTO savePromotion(PromotionDTO.PromotionCreateDTO promotionDTO) throws Exception;

    PromotionDTO.PromotionResponseDTO updatePromotion(PromotionDTO.PromotionCreateDTO promotionDTO, Long id);

    String deletePromotion(Long id);

    List<PromotionDTO.PromotionResponseDTO> findAllPromotions();

    List<PromotionDTO.PromotionResponseDTO> findAllByOrderByIdAsc();

    List<PromotionEntity> findApplicablePromotions(UserEntity user, LocalDate now);

    PromotionDTO.PromotionResponseDTO findPromotionById(Long id);
}
