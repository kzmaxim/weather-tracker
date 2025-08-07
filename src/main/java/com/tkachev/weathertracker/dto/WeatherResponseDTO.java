package com.tkachev.weathertracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WeatherResponseDTO {
    private String name;
    private List<WeatherDTO> weather;
    private CoordinatesDTO coord;
    private CountryDTO sys;
    private TemperatureDTO main;
}
