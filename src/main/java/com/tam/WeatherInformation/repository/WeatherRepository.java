package com.tam.WeatherInformation.repository;

import com.tam.WeatherInformation.entity.WeatherCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WeatherRepository extends JpaRepository<WeatherCache, String> {
}