package com.tkachev.weathertracker.controllers;

import com.tkachev.weathertracker.entities.User;
import com.tkachev.weathertracker.exceptions.UserNotFoundException;
import com.tkachev.weathertracker.services.AuthService;
import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.util.UrlPaths;
import com.tkachev.weathertracker.util.UserValidator;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping(UrlPaths.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserValidator userValidator;


    @GetMapping(UrlPaths.AUTH)
    public String auth() {
        return "redirect:" + UrlPaths.AUTH + UrlPaths.LOGIN;
    }

    @GetMapping(UrlPaths.LOGIN)
    public String login(@ModelAttribute UserDTO userDTO, Model model) {
        model.addAttribute("userDTO", userDTO);
        return "auth/login";
    }

    @GetMapping(UrlPaths.REGISTRATION)
    public String registration(@ModelAttribute UserDTO userDTO, Model model) {
        model.addAttribute("userDTO", userDTO);
        return "auth/registration";
    }

    @PostMapping(UrlPaths.LOGIN)
    public String login(@ModelAttribute @Valid UserDTO userDTO, BindingResult bindingResult, Model model,
                        HttpServletRequest request, HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getAllErrors());
            return UrlPaths.AUTH + UrlPaths.LOGIN;
        }
        Optional<UserDTO> user = authService.findByLoginAndPassword(userDTO.getLogin(), userDTO.getPassword());
        if (user.isEmpty()) {
            model.addAttribute("error", "Invalid login or password");
            return UrlPaths.AUTH + UrlPaths.LOGIN;
        }

        createCookieAndSession(userDTO, response);

        request.getSession(true).setAttribute("userDTO", user.get());

        return "redirect:/";
    }

    @PostMapping(UrlPaths.REGISTRATION)
    public String registration(@ModelAttribute @Valid UserDTO userDTO, BindingResult bindingResult, Model model,
                               HttpServletRequest request, HttpServletResponse response) {
        userValidator.validate(userDTO, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getAllErrors());
            return UrlPaths.AUTH + UrlPaths.REGISTRATION;
        }

        createCookieAndSessionAndUser(userDTO, response);


        return "redirect:" + UrlPaths.AUTH + UrlPaths.LOGIN;
    }

    private void createCookieAndSessionAndUser(@ModelAttribute @Valid UserDTO userDTO, HttpServletResponse response) {
        User userWithSession = authService.createUserWithSession(userDTO);

        createCookie(response, userWithSession);
    }
    private void createCookieAndSession(@ModelAttribute @Valid UserDTO userDTO, HttpServletResponse response) {
        Optional<UserDTO> userDTOfromDB = authService.findByLogin(userDTO.getLogin());
        if (userDTOfromDB.isEmpty()) {
            return;
        }
        User userWithSession = authService.setSessionForUser(userDTOfromDB.get());

        createCookie(response, userWithSession);
    }

    private void createCookie(HttpServletResponse response, User userWithSession) {
        Cookie sessionCookie = new Cookie("SESSION_ID", userWithSession.getSessions().get(userWithSession.getSessions().size() - 1).getId().toString());
        sessionCookie.setMaxAge(3600);
        response.addCookie(sessionCookie);

        Cookie userCookie = new Cookie("USER_ID", String.valueOf(userWithSession.getId()));
        userCookie.setMaxAge(3600);
        response.addCookie(userCookie);
    }

    @PostMapping(UrlPaths.LOGOUT)
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        System.out.println("Начало метода logout");
        UserDTO userDTO = (UserDTO) request.getSession().getAttribute("userDTO");
        if (userDTO != null) {
            authService.deleteSession(userDTO);
        }
        request.getSession().invalidate();

        Cookie userCookie = new Cookie("USER_ID", null);
        userCookie.setMaxAge(0);
        userCookie.setPath("/");
        response.addCookie(userCookie);

        Cookie sessionCookie = new Cookie("SESSION_ID", null);
        sessionCookie.setMaxAge(0);
        sessionCookie.setPath("/");
        response.addCookie(sessionCookie);

        return "redirect:" + UrlPaths.AUTH + UrlPaths.LOGIN;
    }

    @GetMapping(UrlPaths.LOGOUT)
    public String logoutGet() {
        return "redirect:" + UrlPaths.AUTH + UrlPaths.LOGIN;
    }


    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFoundException(UserNotFoundException e, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:" + request.getRequestURI();
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        return "redirect:/error";
    }

}
