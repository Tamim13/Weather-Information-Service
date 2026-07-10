package com.tam.WeatherInformation.service;

import com.tam.WeatherInformation.dto.WeatherResponseDto;
import com.tam.WeatherInformation.entity.WeatherCache;
import com.tam.WeatherInformation.repository.WeatherRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@Service
public class WeatherService {

    private final WeatherRepository weatherRepository;
    private final RestTemplate restTemplate;

    @Value("${weather.api.key}")
    private String apiKey;

    private static final String WEATHER_API_URL = "http://api.weatherapi.com/v1/current.json";

    public WeatherService(WeatherRepository weatherRepository) {
        this.weatherRepository = weatherRepository;
        this.restTemplate = new RestTemplate();
    }

    public WeatherResponseDto getWeather(String city) {
        String normalizedCity = city.trim().toLowerCase();
        long currentTime = System.currentTimeMillis();

        // 1. Check local persistent storage
        Optional<WeatherCache> cachedData = weatherRepository.findById(normalizedCity);

        if (cachedData.isPresent()) {
            WeatherCache cache = cachedData.get();

            // Cache hits within 1 minute (60,000 ms) window
            if ((currentTime - cache.getLastFetched()) < 60000) {
                System.out.println("[CACHE HIT] Returning data from local storage for: " + city);
                return new WeatherResponseDto(
                        cache.getLatitude(),
                        cache.getLongitude(),
                        cache.getTemperature(),
                        cache.getWind(),
                        cache.getHumidity()
                );
            }
        }

        // 2. Cache Miss or Expired -> Call WeatherAPI using standard String formatting
        System.out.println("[CACHE MISS/EXPIRED] Fetching fresh data from WeatherAPI for: " + city);
        try {
            // Encode the city name safely to handle spaces and special characters
            String encodedCity = URLEncoder.encode(normalizedCity, StandardCharsets.UTF_8);

            // Construct the URL string manually
            String url = WEATHER_API_URL + "?key=" + apiKey + "&q=" + encodedCity;

            // Fetch from external resource as a generic Map
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);
            if (response == null) throw new RuntimeException("Empty response from weather service");

            // Parse location data
            Map<String, Object> location = (Map<String, Object>) response.get("location");
            Double lat = (Double) location.get("lat");
            Double lon = (Double) location.get("lon");

            // Parse current weather conditions
            Map<String, Object> current = (Map<String, Object>) response.get("current");
            Double tempC = ((Number) current.get("temp_c")).doubleValue();
            Double windKmh = ((Number) current.get("wind_kph")).doubleValue();
            Integer humidity = ((Number) current.get("humidity")).intValue();

            // 3. Update / Save to persistent database
            WeatherCache entityToSave = new WeatherCache();
            entityToSave.setCity(normalizedCity);
            entityToSave.setLatitude(lat);
            entityToSave.setLongitude(lon);
            entityToSave.setTemperature(tempC);
            entityToSave.setWind(windKmh);
            entityToSave.setHumidity(humidity);
            entityToSave.setLastFetched(currentTime);

            weatherRepository.save(entityToSave);

            return new WeatherResponseDto(lat, lon, tempC, windKmh, humidity);

        } catch (Exception e) {
            throw new RuntimeException("Failed to get weather data: " + e.getMessage());
        }
    }
}