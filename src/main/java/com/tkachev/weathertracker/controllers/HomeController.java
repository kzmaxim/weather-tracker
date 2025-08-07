package com.tkachev.weathertracker.controllers;

import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.dto.WeatherResponseDTO;
import com.tkachev.weathertracker.services.LocationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {

    private final LocationService locationService;

    @GetMapping()
    public String home(Model model, HttpServletRequest request, HttpServletResponse response) {
//        WeatherResponseDTO moscow = openWeatherService.getWeatherByCity("Moscow");
//        WeatherResponseDTO london = openWeatherService.getWeatherByCity("London");
//        WeatherResponseDTO newYork = openWeatherService.getWeatherByCity("New York");
//        WeatherResponseDTO berlin = openWeatherService.getWeatherByCity("Berlin");
//        List<WeatherResponseDTO> cities = List.of(moscow, london, newYork, berlin);

        UserDTO userDTO = (UserDTO)request.getSession().getAttribute("userDTO");

        model.addAttribute("locations", locationService.getAllLocations(userDTO));
        return "index";
    }
}
