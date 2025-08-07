package com.tkachev.weathertracker.repositories;

import com.tkachev.weathertracker.entities.Session;
import com.tkachev.weathertracker.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Integer> {
    List<Session> findAllByUser(User user);
}
