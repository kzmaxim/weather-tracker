package com.tkachev.weathertracker.services;

import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.entities.User;
import com.tkachev.weathertracker.repositories.UserRepository;
import com.tkachev.weathertracker.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Test
    void registrationShouldCreateUser() throws Exception {
        mockMvc.perform(post("/auth/registration")
                .param("login", "test")
                .param("password", "1234")
        ).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/auth/login"));

        Optional<UserDTO> user = authService.findByLogin("test");

        assertTrue(user.isPresent());
        assertEquals("test", user.get().getLogin());
        assertNotEquals("1234", user.get().getPassword());
        assertTrue(PasswordUtil.matches("1234", user.get().getPassword()));
    }

    @Test
    void registrationShouldNotCreateUser() throws Exception {
        UserDTO user = new UserDTO();
        user.setLogin("test");
        user.setPassword("1234");

        authService.createUser(user);

        assertTrue(authService.findByLogin("test").isPresent());

        mockMvc.perform(post("/auth/registration")
                        .param("login", "test")
                        .param("password", "1234")
                )
                .andExpect(status().isOk())
                .andExpect(view().name("/auth/registration"))
                .andExpect(model().attributeHasFieldErrors("userDTO", "login"));
    }

    @Test
    void loginShouldRedirect() throws Exception {
        UserDTO user = new UserDTO();
        user.setLogin("test");
        user.setPassword("1234");

        authService.createUser(user);

        mockMvc.perform(post("/auth/login")
                .param("login", "test")
                .param("password", "1234")
        )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void loginShouldThrowError() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .param("login", "nonexistent_user")
                        .param("password", "wrong_password"))
                .andExpect(status().isOk())
                .andExpect(view().name("/auth/login"))
                .andExpect(model().attribute("error", "Invalid login or password"));
    }

}