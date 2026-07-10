package com.tam.WeatherInformation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WeatherResponseDto {
    private Double latitude;
    private Double longitude;
    private Double temperature;
    private Double wind;
    private Integer humidity;
}