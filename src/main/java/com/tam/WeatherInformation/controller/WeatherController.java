package com.tam.WeatherInformation.controller;

import com.tam.WeatherInformation.dto.WeatherResponseDto;
import com.tam.WeatherInformation.service.WeatherService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/weather")
    public ResponseEntity<?> getWeather(@RequestParam(value = "city", required = false) String city) {
        if (city == null || city.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "City parameter is required. Example: /api/weather?city=Dhaka"
            ));
        }

        try {
            WeatherResponseDto data = weatherService.getWeather(city);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "error", "Could not process request. Ensure city name is valid.",
                    "details", e.getMessage()
            ));
        }
    }
}