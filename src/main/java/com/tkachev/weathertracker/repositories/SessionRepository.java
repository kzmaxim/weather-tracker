package com.tkachev.weathertracker.repositories;

import com.tkachev.weathertracker.entities.Session;
import com.tkachev.weathertracker.entities.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Integer> {
    List<Session> findAllByUser(@NotNull(message = "User should not be null") User user);
}
