package com.tkachev.weathertracker.controllers;

import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.services.LocationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {

    private final LocationService locationService;

    @GetMapping()
    public String home(Model model, HttpServletRequest request, HttpServletResponse response) {

        UserDTO userDTO = (UserDTO)request.getSession().getAttribute("userDTO");

        model.addAttribute("locations", locationService.getAllLocations(userDTO));
        return "index";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        return "redirect:/error";
    }
}
