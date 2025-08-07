package com.tkachev.weathertracker.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoordinatesDTO {
    private Double lat;
    private Double lon;
}
