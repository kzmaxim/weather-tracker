package com.tkachev.weathertracker.services;

import com.tkachev.weathertracker.dto.FindResponseDTO;
import com.tkachev.weathertracker.dto.WeatherResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Service
public class OpenWeatherService {

    private final WebClient webClient;
    private final String API_KEY;

    @Autowired
    public OpenWeatherService(@Value("${openweather.api.key}") String apiKey) {
        this.API_KEY = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://api.openweathermap.org/data/2.5")
                .build();
    }

    public OpenWeatherService( @Value("${openweather.api.key}") String apiKey, WebClient webClient) {
        this.API_KEY = apiKey;
        this.webClient = webClient;
    }

    @Cacheable(value = "weather", key = "#city")
    public List<WeatherResponseDTO> getWeatherByCity(String city) {
        FindResponseDTO response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/find")
                        .queryParam("q", city)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(FindResponseDTO.class)
                .block();
        return response != null ? response.getList() : List.of();
    }

    @Cacheable(value = "weather", key = "#city + ',' + #country")
    public List<WeatherResponseDTO> getWeatherByCityAndCountry(String city, String country) {
        FindResponseDTO response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/find")
                        .queryParam("q", city + "," + country)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(FindResponseDTO.class)
                .block();
        return response != null ? response.getList() : List.of();
    }

    @Cacheable(value = "weather", key = "#city")
    public List<WeatherResponseDTO> getWeatherByCityAndStateAndCountry(String city, String state, String country) {
        FindResponseDTO response =  webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/find")
                        .queryParam("q", city + "," + state + "," + country)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(FindResponseDTO.class)
                .block();
        return response != null ? response.getList() : List.of();
    }

    @Cacheable(value = "weather", key = "'lat=' + #lat + ',lon=' + #lon")
    public List<WeatherResponseDTO> getWeatherByCoordinates(double latitude, double longitude) {
        FindResponseDTO response = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/find")
                        .queryParam("lat", latitude)
                        .queryParam("lon", longitude)
                        .queryParam("appid", API_KEY)
                        .build())
                .retrieve()
                .bodyToMono(FindResponseDTO.class)
                .block();
        return response != null ? response.getList() : List.of();
    }
}
