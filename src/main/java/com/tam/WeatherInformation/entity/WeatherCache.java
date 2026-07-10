package com.tam.WeatherInformation.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "weather_cache")
@Data
public class WeatherCache {
    @Id
    private String city; // Normalized lower-case city name
    private Double latitude;
    private Double longitude;
    private Double temperature;
    private Double wind;
    private Integer humidity;
    private Long lastFetched;
}