package com.dudu.powerbank.business.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

public class RentalPointDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RentalPointCreateDTO {
        private String name;
        private String address;
        private Double latitude;
        private Double longitude;
        private LocalTime openingTime;
        private LocalTime closingTime;
        private String operatingDays;
        private String contactPhone;
        private String contactEmail;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RentalPointResponseDTO {
        private Long id;
        private String name;
        private String address;
        private Double latitude;
        private Double longitude;
        private LocalTime openingTime;
        private LocalTime closingTime;
        private String operatingDays;
        private String contactPhone;
        private String contactEmail;
        private String description;
        private List<CabinetDTO.CabinetSummaryDTO> cabinets;
        private List<UserDTO.UserSummaryDTO> salesmen;
        private boolean isOpen;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RentalPointSummaryDTO {
        private Long id;
        private String name;
        private String address;
        private Double latitude;
        private Double longitude;
        private LocalTime openingTime;
        private LocalTime closingTime;
        private String operatingDays;
        private boolean isOpen;
        private Integer totalCabinets;
        private Integer totalSalesmen;
    }
}