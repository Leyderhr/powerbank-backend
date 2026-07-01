package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.business.persistence.entity.*;
import com.dudu.powerbank.business.persistence.repository.IAppliedPromotionRepository;
import com.dudu.powerbank.business.persistence.repository.IPromotionRepository;
import com.dudu.powerbank.business.persistence.repository.IRentRepository;
import com.dudu.powerbank.business.persistence.repository.IUserRepository;
import com.dudu.powerbank.business.presentation.dto.AppliedPromotionDTO;
import com.dudu.powerbank.business.service.interfaces.IAppliedPromotionService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppliedPromotionServiceImpl implements IAppliedPromotionService {

    @Autowired
    private IAppliedPromotionRepository appliedPromotionRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private IRentRepository rentRepository;

    @Autowired
    private IPromotionRepository promotionRepository;


    private final ModelMapper modelMapper = new ModelMapper();

    @Override
    public void saveAppliedPromotion(AppliedPromotionEntity appliedPromotion) throws Exception {

        try {
            appliedPromotionRepository.save(appliedPromotion);
            //return modelMapper.map(appliedPromotion, AppliedPromotionDTO.AppliedPromotionResponseDTO.class);
        }catch (Exception e){
            throw new Exception("Error saving applied promotion: " + e.getMessage());
        }

    }

    @Override
    public AppliedPromotionDTO.AppliedPromotionResponseDTO updateAppliedPromotion(AppliedPromotionDTO.AppliedPromotionCreateDTO appliedPromotionDTO, Long id) {

        if(!appliedPromotionRepository.existsById(id)){
            throw new RuntimeException("Applied promotion not found with ID: " + id);
        }

        try {
            AppliedPromotionEntity savedAppliedPromotion = modelMapper.map(appliedPromotionDTO, AppliedPromotionEntity.class);
            savedAppliedPromotion.setId(id);

            UserEntity user = userRepository.findById(appliedPromotionDTO.getUser()).
                    orElseThrow(() -> new RuntimeException("User not found"));

            savedAppliedPromotion.setUser(user);

            PromotionEntity promotion = promotionRepository.findById(appliedPromotionDTO.getPromotionRule()).
                    orElseThrow(() -> new RuntimeException("Cabinet not found"));

            savedAppliedPromotion.setPromotionRule(promotion);

            RentEntity rent = rentRepository.findById(appliedPromotionDTO.getRent()).
                    orElseThrow(() -> new RuntimeException("Cabinet not found"));

            savedAppliedPromotion.setRent(rent);

            appliedPromotionRepository.save(savedAppliedPromotion);
            return modelMapper.map(savedAppliedPromotion, AppliedPromotionDTO.AppliedPromotionResponseDTO.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error updating applied promotion: " + e.getMessage());
        }
    }

    @Override
    public List<AppliedPromotionDTO.AppliedPromotionResponseDTO> findAllAppliedPromotion() {

        try {
            return appliedPromotionRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, AppliedPromotionDTO.AppliedPromotionResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all applied promotions: " + e.getMessage());
        }
    }

    @Override
    public List<AppliedPromotionDTO.AppliedPromotionResponseDTO> findAllByOrderByIdAsc() {

        try {
            return appliedPromotionRepository.findAll().stream()
                    .map(p -> modelMapper.map(p, AppliedPromotionDTO.AppliedPromotionResponseDTO.class))
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException("Error finding all applied promotions: " + e.getMessage());
        }
    }

    @Override
    public AppliedPromotionDTO.AppliedPromotionResponseDTO findAppliedPromotionById(Long id) {

        AppliedPromotionEntity appliedPromotion = appliedPromotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Applied promotion not found with ID: " + id));

        return modelMapper.map(appliedPromotion, AppliedPromotionDTO.AppliedPromotionResponseDTO.class);
    }

    @Override
    public String deleteAppliedPromotion(Long id) {

        if(!appliedPromotionRepository.existsById(id)){
           throw new RuntimeException("Applied promotion not found with ID: " + id);
        }

        appliedPromotionRepository.deleteById(id);
        return "Applied promotion deleted";
    }
}
