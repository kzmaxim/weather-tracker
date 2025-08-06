package com.tkachev.weathertracker.util;

import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.repositories.UserRepository;
import com.tkachev.weathertracker.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserValidator implements Validator {

    private final AuthService authService;

    @Override
    public boolean supports(Class<?> clazz) {
        return UserDTO.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        UserDTO user = (UserDTO) target;
        Optional<UserDTO> userFromDB = authService.findByLogin(user.getLogin());
        if (userFromDB.isPresent() && authService.findByLogin(user.getLogin()).isPresent()) {
            errors.rejectValue("login", "", "User already exists");
        }
    }
}
