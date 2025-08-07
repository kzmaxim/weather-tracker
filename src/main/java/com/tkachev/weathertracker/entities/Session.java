package com.tkachev.weathertracker.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode
@Entity
@Table(name="sessions")
public class Session {
    @Id
    private UUID id;

    @NotNull(message = "User should not be null")
    @ManyToOne
    @JoinColumn(name="userid", referencedColumnName = "id")
    private User user;

    @Column(name="expiresat")
    private LocalDateTime expiresAt;

    @Override
    public String toString() {
        return "Session{" +
                "id=" + id +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
