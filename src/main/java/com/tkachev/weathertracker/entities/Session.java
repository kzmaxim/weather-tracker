package com.tkachev.weathertracker.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name="sessions")
public class Session {
    @Id
    private UUID id;

    @NotNull(message = "User should not be null")
    @ManyToOne
    @JoinColumn(name="userId", referencedColumnName = "id")
    private User user;

    private LocalDateTime expiresAt;
}
