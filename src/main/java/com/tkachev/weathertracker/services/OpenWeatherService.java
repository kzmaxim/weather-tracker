package com.tkachev.weathertracker.services;

import com.tkachev.weathertracker.dto.WeatherResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class OpenWeatherService {

    private final WebClient webClient;
    private final String API_KEY;

    public OpenWeatherService(@Value("${openweather.api.key}") String apiKey) {
        this.API_KEY = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openweathermap.org/data/2.5")
                .build();
    }

    @Cacheable(value = "weather", key = "#city")
    public WeatherResponseDTO getWeatherByCity(String city) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/weather")
                        .queryParam("q", city)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(WeatherResponseDTO.class)
                .block();
    }

    @Cacheable(value = "weather", key = "#city + ',' + #country")
    public WeatherResponseDTO getWeatherByCityAndCountry(String city, String country) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/weather")
                        .queryParam("q", city + "," + country)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(WeatherResponseDTO.class)
                .block();
    }

    @Cacheable(value = "weather", key = "#city")
    public WeatherResponseDTO getWeatherByCityAndStateAndCountry(String city, String state, String country) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/weather")
                        .queryParam("q", city + "," + state + "," + country)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(WeatherResponseDTO.class)
                .block();
    }

    @Cacheable(value = "weather", key = "#city")
    public WeatherResponseDTO getWeatherByCoordinates(double latitude, double longitude) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/weather")
                        .queryParam("lat", latitude)
                        .queryParam("lon", longitude)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(WeatherResponseDTO.class)
                .block();
    }
}
