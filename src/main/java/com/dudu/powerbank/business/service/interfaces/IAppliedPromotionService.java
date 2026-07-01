package com.dudu.powerbank.business.service.interfaces;

import com.dudu.powerbank.business.persistence.entity.AppliedPromotionEntity;
import com.dudu.powerbank.business.presentation.dto.AppliedPromotionDTO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IAppliedPromotionService {

    void saveAppliedPromotion(AppliedPromotionEntity appliedPromotionDTO) throws Exception;

    AppliedPromotionDTO.AppliedPromotionResponseDTO updateAppliedPromotion(AppliedPromotionDTO.AppliedPromotionCreateDTO appliedPromotionDTO, Long id);

    List<AppliedPromotionDTO.AppliedPromotionResponseDTO> findAllAppliedPromotion();

    List<AppliedPromotionDTO.AppliedPromotionResponseDTO> findAllByOrderByIdAsc();

    AppliedPromotionDTO.AppliedPromotionResponseDTO findAppliedPromotionById(Long id);

    String deleteAppliedPromotion(Long id);

}
