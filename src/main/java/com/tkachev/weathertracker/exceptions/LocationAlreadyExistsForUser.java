package com.tkachev.weathertracker.exceptions;

public class LocationAlreadyExistsForUser extends RuntimeException {
    public LocationAlreadyExistsForUser() {
        super("Location already exists for this user");
    }
}
