package com.tkachev.weathertracker.filters;

import com.tkachev.weathertracker.services.AuthService;
import com.tkachev.weathertracker.dto.UserDTO;
import com.tkachev.weathertracker.util.Roles;
import com.tkachev.weathertracker.util.UrlPaths;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.Optional;

@WebFilter("/*")
@RequiredArgsConstructor
public class AuthFilter implements Filter {

    private final AuthService authService;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletResponse response = (HttpServletResponse)servletResponse;
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        String requestURI = request.getRequestURI();
        Cookie[] cookies = request.getCookies();
        String login = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName() != null && cookie.getName().equals("USER")) {
                    login = (String)cookie.getValue();
                }
            }
        }

        HttpSession session = request.getSession(false);
        boolean isAuthenticated = (session != null) && session.getAttribute("userDTO") != null;

        if (isPublicPath(requestURI)) {
            if (!isAuthenticated && login != null) {
                Optional<UserDTO> userDTO = authService.findByLogin(login);
                if (userDTO.isPresent()) {
                    session = request.getSession(true);
                    session.setAttribute("userDTO", userDTO.get());
                    session.setAttribute("role", Roles.USER);
                }
            }

            filterChain.doFilter(request, response); // Пропускаем дальше
            return;
        }
        if (isAuthenticated) {
            filterChain.doFilter(request, response);
            return;
        }

        response.sendRedirect(UrlPaths.AUTH + UrlPaths.LOGIN);



    }

    private boolean isPublicPath(String path) {
        return UrlPaths.PUBLIC_PATHS.contains(path);
    }
}
