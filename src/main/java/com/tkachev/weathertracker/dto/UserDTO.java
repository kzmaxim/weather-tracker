package com.tkachev.weathertracker.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class UserDTO {
    @NotNull(message = "Login should not be null")
    private String login;

    @NotNull(message = "Password should not be null")
    private String password;
}
