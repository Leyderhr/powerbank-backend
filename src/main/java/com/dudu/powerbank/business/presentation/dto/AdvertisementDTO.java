package com.dudu.powerbank.business.presentation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
public class AdvertisementDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdvertisementCreateDTO {
        @NotBlank(message = "Title is required")
        private String title;

        @NotNull(message = "File type is required")
        @Min(value = 1, message = "File type must be 1 (image) or 2 (video)")
        @Max(value = 2, message = "File type must be 1 (image) or 2 (video)")
        private Integer fileType;

        private String url1; // Horizontal URL

        private String url2; // Vertical URL

        @Min(value = 0, message = "Play time must be at least 0")
        private Integer playTime;

        @NotNull(message = "Weight is required")
        @Min(value = 0, message = "Weight must be at least 0")
        private Integer weight;

        @Min(value = 0, message = "Screen brightness must be between 0 and 255")
        @Max(value = 255, message = "Screen brightness must be between 0 and 255")
        private Integer screenBrightness;

        private Boolean active;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdvertisementResponseDTO {
        private Long id;
        private String title;
        private Integer fileType;
        private String url1;
        private String url2;
        private Integer playTime;
        private Integer weight;
        private Integer screenBrightness;
        private Boolean active;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdvertisementSummaryDTO {
        private Long id;
        private String title;
        private Integer fileType;
        private Integer weight;
        private Boolean active;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AdvertResponse {
        private Long id;
        private String title;
        private Integer fileType;
        private String url1;
        private String url2;
        private Integer playTime;
        private Integer weight;
        private Integer screenBrightness;
    }

    // DTO para respuesta de lista del API de gabinetes (protocolo MQTT)
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AdvertListResponse {
        private int code;
        private int type;
        private List<AdvertResponse> data;
        private String msg;
        private Long time;
    }

}
