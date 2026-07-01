package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.exception.ResourceNotFoundException;
import com.dudu.powerbank.business.persistence.entity.PromotionEntity;
import com.dudu.powerbank.business.persistence.entity.PromotionType;
import com.dudu.powerbank.business.persistence.entity.UserEntity;
import com.dudu.powerbank.business.persistence.entity.UserType;
import com.dudu.powerbank.business.persistence.repository.IPromotionRepository;
import com.dudu.powerbank.business.presentation.dto.PromotionDTO;
import com.dudu.powerbank.business.service.interfaces.IPromotionService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements IPromotionService {

    private final IPromotionRepository promotionRepository;
    private final ModelMapper modelMapper;

    @Override
    public PromotionDTO.PromotionResponseDTO savePromotion(PromotionDTO.PromotionCreateDTO promotionDTO) {
        try {
            PromotionEntity savedPromotion = promotionRepository.save(modelMapper.map(promotionDTO, PromotionEntity.class));
            return modelMapper.map(savedPromotion, PromotionDTO.PromotionResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error saving promotion: " + e.getMessage(), e);
        }
    }

    @Override
    public PromotionDTO.PromotionResponseDTO updatePromotion(PromotionDTO.PromotionCreateDTO promotionDTO, Long id) {
        if (!promotionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Promotion not found with ID: " + id);
        }
        try {
            PromotionEntity savedPromotion = modelMapper.map(promotionDTO, PromotionEntity.class);
            savedPromotion.setId(id);
            promotionRepository.save(savedPromotion);
            return modelMapper.map(savedPromotion, PromotionDTO.PromotionResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error updating promotion: " + e.getMessage(), e);
        }
    }

    @Override
    public String deletePromotion(Long id) {
        PromotionEntity promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion not found with ID: " + id));
        promotionRepository.deleteById(id);
        return "Promotion deleted";
    }

    @Override
    public List<PromotionDTO.PromotionResponseDTO> findAllPromotions() {
        try {
            return promotionRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, PromotionDTO.PromotionResponseDTO.class))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Error finding all promotions: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PromotionDTO.PromotionResponseDTO> findAllByOrderByIdAsc() {
        try {
            return promotionRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, PromotionDTO.PromotionResponseDTO.class))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Error finding all promotions: " + e.getMessage(), e);
        }
    }

    @Override
    public PromotionDTO.PromotionResponseDTO findPromotionById(Long id) {
        PromotionEntity promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion not found with ID: " + id));
        return modelMapper.map(promotion, PromotionDTO.PromotionResponseDTO.class);
    }

    @Override
    public List<PromotionEntity> findApplicablePromotions(UserEntity user, LocalDate now) {
        LocalDateTime nowDateTime = now.atStartOfDay();
        return promotionRepository.findAllByOrderByIdAsc().stream()
                .filter(promotion -> Boolean.TRUE.equals(promotion.getIsActive()))
                .filter(promotion -> promotion.getTargetUserType() == UserType.ALL || promotion.getTargetUserType() == user.getUserType())
                .filter(promotion -> promotion.getStartDate() == null || !promotion.getStartDate().isAfter(nowDateTime))
                .filter(promotion -> promotion.getEndDate() == null || !promotion.getEndDate().isBefore(nowDateTime))
                .filter(promotion -> promotion.getMinBalanceRequired() == null || user.getAccountBalance() >= promotion.getMinBalanceRequired())
                .collect(Collectors.toList());
    }

    public PromotionEntity selectBestPromotion(List<PromotionEntity> promotions) {
        return promotions.stream()
                .filter(PromotionEntity::getIsActive)
                .filter(promotion -> promotion.getType() != PromotionType.BONUS_CREDIT)
                .max(Comparator.comparingDouble(promotion -> {
                    double freeMinutesScore = promotion.getFreeMinutes() != null ? promotion.getFreeMinutes() : 0;
                    double discountScore = 0;
                    if (promotion.getDiscountValue() != null) {
                        switch (promotion.getType()) {
                            case FIXED_DISCOUNT -> discountScore = promotion.getDiscountValue();
                            case PERCENTAGE_DISCOUNT -> discountScore = promotion.getDiscountValue() * 100;
                            default -> discountScore = 0;
                        }
                    }
                    return freeMinutesScore + discountScore;
                }))
                .orElse(null);
    }
}