package com.dudu.powerbank.protocol.controller;

import cn.hutool.crypto.SecureUtil;
import com.dudu.powerbank.business.persistence.entity.AdvertisementEntity;
import com.dudu.powerbank.business.persistence.repository.IAdvertisementRepository;
import com.dudu.powerbank.business.presentation.dto.AdvertisementDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "Advertisement API")
@RequestMapping("/api/advert/rentbox/distribute")
public class AdvertisementController {

    private final IAdvertisementRepository advertisementRepository;

    @Operation(summary = "Get advertisement list for cabinet")
    @GetMapping("/list")
    public AdvertisementDTO.AdvertListResponse getAdvertisementList(
            @RequestParam String uuid,
            @RequestParam String position,
            @RequestParam String sign) {

        log.info("Advertisement list requested - uuid: {}, position: {}", uuid, position);

        // Validate signature
        String expectedSign = SecureUtil.md5(String.format("position=%s|uuid=%s", position, uuid));
        if (!expectedSign.equals(sign)) {
            log.warn("Invalid signature - uuid: {}, expected: {}, received: {}", uuid, expectedSign, sign);
            return new AdvertisementDTO.AdvertListResponse(400, 1, List.of(), "Invalid signature", System.currentTimeMillis());
        }

        // Get active advertisements ordered by weight
        List<AdvertisementEntity> ads = advertisementRepository.findByActiveTrueOrderByWeightDesc();
        
        List<AdvertisementDTO.AdvertResponse> data = ads.stream()
                .map(ad -> new AdvertisementDTO.AdvertResponse(
                        ad.getId(),
                        ad.getTitle(),
                        ad.getFileType(),
                        ad.getUrl1(),
                        ad.getUrl2(),
                        ad.getPlayTime(),
                        ad.getWeight(),
                        ad.getScreenBrightness()
                ))
                .collect(Collectors.toList());

        log.info("Advertisement list returned - uuid: {}, count: {}", uuid, data.size());
        return new AdvertisementDTO.AdvertListResponse(200, 0, data, "OK", System.currentTimeMillis());
    }
}
