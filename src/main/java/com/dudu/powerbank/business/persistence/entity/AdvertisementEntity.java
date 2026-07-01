package com.dudu.powerbank.business.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "advertisement")
public class AdvertisementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "file_type", nullable = false)
    private Integer fileType; // 1=image, 2=video

    @Column(name = "url_horizontal")
    private String url1;

    @Column(name = "url_vertical")
    private String url2;

    @Column(name = "play_time")
    private Integer playTime;

    @Column(nullable = false)
    private Integer weight = 0;

    @Column(name = "screen_brightness")
    private Integer screenBrightness = 255;

    @Column(nullable = false)
    private Boolean active = true;
}
