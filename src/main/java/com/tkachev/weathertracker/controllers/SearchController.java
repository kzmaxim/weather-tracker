package com.tkachev.weathertracker.controllers;

import com.tkachev.weathertracker.dto.WeatherResponseDTO;
import com.tkachev.weathertracker.services.OpenWeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final OpenWeatherService openWeatherService;

    @GetMapping
    public String search(@RequestParam(value = "q", required = false) String searchQuery, Model model) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return "search";
        }
        String[] params = searchQuery.split(",");
        for (int i = 0; i < params.length; i++) {
            params[i] = params[i].trim();
        }
        if (params.length == 1) {
            WeatherResponseDTO weatherByCity = openWeatherService.getWeatherByCity(params[0]);
            model.addAttribute("city", weatherByCity);
        } else if (params.length == 2) {
            WeatherResponseDTO weatherByCityAndCountry = openWeatherService.getWeatherByCityAndCountry(params[0], params[1]);
            model.addAttribute("city", weatherByCityAndCountry);
            model.addAttribute("country", params[1]);
        } else if (params.length == 3) {
            WeatherResponseDTO weatherByCityAndStateAndCountry = openWeatherService.getWeatherByCityAndStateAndCountry(params[0], params[1], params[2]);
            model.addAttribute("city", weatherByCityAndStateAndCountry);
            model.addAttribute("state", params[1]);
            model.addAttribute("country", params[2]);
        } else {
            model.addAttribute("error", "Invalid search query");
        }
        return "search";
    }

}
