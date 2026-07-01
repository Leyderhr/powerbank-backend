package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.exception.ResourceNotFoundException;
import com.dudu.powerbank.business.persistence.entity.*;
import com.dudu.powerbank.business.persistence.repository.IAppliedPromotionRepository;
import com.dudu.powerbank.business.persistence.repository.IPromotionRepository;
import com.dudu.powerbank.business.persistence.repository.IRentRepository;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import com.dudu.powerbank.business.presentation.dto.AppliedPromotionDTO;
import com.dudu.powerbank.business.service.interfaces.IAppliedPromotionService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppliedPromotionServiceImpl implements IAppliedPromotionService {

    private final IAppliedPromotionRepository appliedPromotionRepository;
    private final IUserRepository userRepository;
    private final IRentRepository rentRepository;
    private final IPromotionRepository promotionRepository;
    private final ModelMapper modelMapper;

    @Override
    public void saveAppliedPromotion(AppliedPromotionEntity appliedPromotion) {
        try {
            appliedPromotionRepository.save(appliedPromotion);
        } catch (Exception e) {
            throw new RuntimeException("Error saving applied promotion: " + e.getMessage(), e);
        }
    }

    @Override
    public AppliedPromotionDTO.AppliedPromotionResponseDTO updateAppliedPromotion(
            AppliedPromotionDTO.AppliedPromotionCreateDTO appliedPromotionDTO, Long id) {

        if (!appliedPromotionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Applied promotion not found with ID: " + id);
        }

        try {
            AppliedPromotionEntity savedAppliedPromotion = modelMapper.map(appliedPromotionDTO, AppliedPromotionEntity.class);
            savedAppliedPromotion.setId(id);

            UserEntity user = userRepository.findById(appliedPromotionDTO.getUser())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            savedAppliedPromotion.setUser(user);

            PromotionEntity promotion = promotionRepository.findById(appliedPromotionDTO.getPromotionRule())
                    .orElseThrow(() -> new ResourceNotFoundException("Promotion not found"));
            savedAppliedPromotion.setPromotionRule(promotion);

            RentEntity rent = rentRepository.findById(appliedPromotionDTO.getRent())
                    .orElseThrow(() -> new ResourceNotFoundException("Rent not found"));
            savedAppliedPromotion.setRent(rent);

            appliedPromotionRepository.save(savedAppliedPromotion);
            return modelMapper.map(savedAppliedPromotion, AppliedPromotionDTO.AppliedPromotionResponseDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error updating applied promotion: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AppliedPromotionDTO.AppliedPromotionResponseDTO> findAllAppliedPromotion() {
        try {
            return appliedPromotionRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, AppliedPromotionDTO.AppliedPromotionResponseDTO.class))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Error finding all applied promotions: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AppliedPromotionDTO.AppliedPromotionResponseDTO> findAllByOrderByIdAsc() {
        try {
            return appliedPromotionRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, AppliedPromotionDTO.AppliedPromotionResponseDTO.class))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Error finding all applied promotions: " + e.getMessage(), e);
        }
    }

    @Override
    public AppliedPromotionDTO.AppliedPromotionResponseDTO findAppliedPromotionById(Long id) {
        AppliedPromotionEntity appliedPromotion = appliedPromotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Applied promotion not found with ID: " + id));
        return modelMapper.map(appliedPromotion, AppliedPromotionDTO.AppliedPromotionResponseDTO.class);
    }

    @Override
    public String deleteAppliedPromotion(Long id) {
        if (!appliedPromotionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Applied promotion not found with ID: " + id);
        }
        appliedPromotionRepository.deleteById(id);
        return "Applied promotion deleted";
    }
}