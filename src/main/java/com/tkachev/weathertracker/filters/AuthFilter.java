package com.tkachev.weathertracker.filters;

import com.tkachev.weathertracker.entities.User;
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
        String userId = null;
        String sessionId = null;

        if (isLogoutPath(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("USER_ID".equals(cookie.getName())) {
                    userId = cookie.getValue();
                }
                if ("SESSION_ID".equals(cookie.getName())) {
                    sessionId = cookie.getValue();
                }
                if (request.getAttribute("userDTO") == null ) {
                    authService.findByLogin(userId).ifPresent(userDTO -> request.setAttribute("userDTO", userDTO));
                }
            }
        }

        HttpSession session = request.getSession(false);
        boolean isAuthenticated = (session != null) && session.getAttribute("userDTO") != null;

        if (isPublicPath(requestURI)) {
            if (!isAuthenticated && userId != null && sessionId != null) {
                Optional<UserDTO> userDTO = authService.findByLogin(userId);
                if (userDTO.isPresent()) {
                    authService.setSessionForUser(userDTO.get());
                    request.getSession(true).setAttribute("userDTO", userDTO.get());
                }
            }
            filterChain.doFilter(request, response);
            return;
        }
        if (isAuthenticated) {
            filterChain.doFilter(request, response);
            return;
        }

        response.sendRedirect(UrlPaths.AUTH + UrlPaths.LOGIN);
    }

    private boolean isLogoutPath(String path) {
        return path.equals(UrlPaths.AUTH + UrlPaths.LOGOUT);
    }

    private boolean isPublicPath(String path) {
        return UrlPaths.PUBLIC_PATHS.contains(path);
    }
}
