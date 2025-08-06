package com.tkachev.weathertracker.controllers;

import com.tkachev.weathertracker.services.AuthService;
import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.util.Roles;
import com.tkachev.weathertracker.util.UrlPaths;
import com.tkachev.weathertracker.util.UserValidator;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping(UrlPaths.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserValidator userValidator;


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

        HttpSession session = request.getSession(true);
        session.setAttribute("userDTO", user.get());
        session.setAttribute("role", Roles.USER);

        Cookie cookie = new Cookie("USER", user.get().getLogin());
        cookie.setMaxAge(3600);
        response.addCookie(cookie);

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

        authService.createUser(userDTO);

        HttpSession session = request.getSession(true);
        session.setAttribute("userDTO", userDTO);
        session.setAttribute("role", Roles.USER);

        Cookie cookie = new Cookie("USER", userDTO.getLogin());
        cookie.setMaxAge(3600);
        response.addCookie(cookie);

        return "redirect:" + UrlPaths.AUTH + UrlPaths.LOGIN;
    }

    @PostMapping(UrlPaths.LOGOUT)
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        request.getSession().invalidate();

        Cookie cookie = new Cookie("USER", null);
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return "redirect:" + UrlPaths.AUTH + UrlPaths.LOGIN;
    }

}
