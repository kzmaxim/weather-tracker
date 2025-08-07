package com.tkachev.weathertracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TemperatureDTO {
    private double temp;

    public String getTempInCelsius() {
        double celsius = temp - 273.15;
        String prefix = celsius < 0 ? "-" : "+";
        if (celsius == 0) {
            prefix = "";
        }
        return prefix + String.format("%.1f", Math.abs(celsius)) + "°C";
    }
}
