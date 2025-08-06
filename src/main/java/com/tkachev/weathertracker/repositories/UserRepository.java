package com.tkachev.weathertracker.repositories;

import com.tkachev.weathertracker.entities.User;
import jakarta.validation.constraints.NotNull;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByLoginAndPassword(String username, String password);

    Optional<User> findByLogin(String login);
}
