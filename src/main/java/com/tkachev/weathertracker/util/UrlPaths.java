package com.tkachev.weathertracker.util;

import java.util.Set;

public class UrlPaths {
    public static final String AUTH = "/auth";
    public static final String REGISTRATION = "/registration";
    public static final String LOGIN = "/login";
    public static final String LOGOUT = "/logout";

    public static final Set<String> PUBLIC_PATHS = Set.of("/auth/registration", "/auth/login");
}
