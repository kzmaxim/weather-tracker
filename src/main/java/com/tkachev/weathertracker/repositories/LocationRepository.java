package com.tkachev.weathertracker.repositories;

import com.tkachev.weathertracker.entities.Location;
import com.tkachev.weathertracker.entities.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationRepository extends JpaRepository<Location, Integer> {
    List<Location> findAllByUser(@NotNull(message = "User should not be null") User user);
    List<Location> findAllByUserLogin(String login);
    Optional<Location> findByNameAndUser(String name, User user);
}
