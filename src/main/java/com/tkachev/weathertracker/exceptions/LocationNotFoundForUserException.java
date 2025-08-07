package com.tkachev.weathertracker.exceptions;

public class LocationNotFoundForUserException extends RuntimeException {
    public LocationNotFoundForUserException() {
        super("Location not found for this user");
    }
}
