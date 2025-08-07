package com.tkachev.weathertracker.controllers;

import com.tkachev.weathertracker.dto.LocationDTO;
import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.dto.WeatherResponseDTO;
import com.tkachev.weathertracker.exceptions.LocationAlreadyExistsForUser;
import com.tkachev.weathertracker.exceptions.LocationNotFoundForUserException;
import com.tkachev.weathertracker.exceptions.UserNotFoundException;
import com.tkachev.weathertracker.services.LocationService;
import com.tkachev.weathertracker.services.OpenWeatherService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;


@Controller
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final OpenWeatherService openWeatherService;
    private final LocationService locationService;

    @GetMapping
    public String search(@RequestParam(value="location", required = false) String searchQuery, Model model) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return "search";
        }
        String[] params = searchQuery.split(",");
        for (int i = 0; i < params.length; i++) {
            params[i] = params[i].trim();
        }
        if (params.length == 1) {
            List<WeatherResponseDTO> weatherByCity = openWeatherService.getWeatherByCity(params[0]);
            model.addAttribute("locations", weatherByCity);
        } else if (params.length == 2) {
            try {
                double lat = Double.parseDouble(params[0]);
                double lon = Double.parseDouble(params[1]);
                List<WeatherResponseDTO> weatherByCoordinates = openWeatherService.getWeatherByCoordinates(lat, lon);
                model.addAttribute("locations", weatherByCoordinates);
            } catch (NumberFormatException e) {
                // If parsing fails, treat as city and country
                List<WeatherResponseDTO> weatherByCityAndCountry = openWeatherService.getWeatherByCityAndCountry(params[0], params[1]);
                model.addAttribute("locations", weatherByCityAndCountry);
            }
        } else if (params.length == 3) {
            List<WeatherResponseDTO> weatherByCityAndStateAndCountry = openWeatherService.getWeatherByCityAndStateAndCountry(params[0], params[1], params[2]);
            model.addAttribute("locations", weatherByCityAndStateAndCountry);
        } else {
            model.addAttribute("error", "Invalid search query");
        }
        return "search";
    }


    @PostMapping
    public String addLocation(@ModelAttribute WeatherResponseDTO weatherResponseDTO, HttpServletRequest request, Model model) {
        if (weatherResponseDTO == null) {
            model.addAttribute("error", "Location cannot be empty");
            return "search";
        }
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("userDTO");
        locationService.addLocation(userDTO, weatherResponseDTO);
        model.addAttribute("location", weatherResponseDTO);
        return "redirect:/search?location=" + weatherResponseDTO.getName();
    }


    @PostMapping("/delete")
    public String deleteLocation(@ModelAttribute LocationDTO locationDTO, HttpServletRequest request) {
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("userDTO");
        locationService.deleteLocation(userDTO, locationDTO);
        return "redirect:/";
    }


    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFoundException(UserNotFoundException e, Model model,  RedirectAttributes redirectAttributes, HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/search?location=" + request.getParameter("name");
    }

    @ExceptionHandler(LocationNotFoundForUserException.class)
    public String handleLocationNotFoundForUserException(LocationNotFoundForUserException e, Model model,  RedirectAttributes redirectAttributes, HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/search?location=" + request.getParameter("name");
    }

    @ExceptionHandler(LocationAlreadyExistsForUser.class)
    public String handleLocationAlreadyExistsForUserException(LocationAlreadyExistsForUser e, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/search?location=" + request.getParameter("name");
    }

    //TODO:
    // добавить исключения на каждую ситуацию и обработку ошибок в контроллере:
    // 1. Просмотреть исключения в AuthController
    // 2. Просмотреть исключения в HomeController

}
