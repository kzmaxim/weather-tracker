package com.tkachev.weathertracker.dto;

import com.tkachev.weathertracker.entities.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationDTO {
    @NotNull(message = "Name should not be null")
    private String name;

    @ManyToOne
    @JoinColumn(name="userId", referencedColumnName = "id")
    private User user;

    private Double latitude;

    private Double longitude;
}
