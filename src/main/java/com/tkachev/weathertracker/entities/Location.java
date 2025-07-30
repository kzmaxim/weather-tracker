package com.tkachev.weathertracker.entities;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name="locations")
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull(message = "Name should not be null")
    private String name;

    @NotNull(message = "User should not be null")
    @ManyToOne
    @JoinColumn(name="userId", referencedColumnName = "id")
    private User user;

    @NotNull(message = "Latitude should not be null")
    private Double latitude;

    @NotNull(message = "Longitude should not be null")
    private Double longitude;
}
