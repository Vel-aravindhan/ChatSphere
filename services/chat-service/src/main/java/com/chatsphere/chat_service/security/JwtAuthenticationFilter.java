package com.chatsphere.chat_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String USER_ID_ATTRIBUTE = "authUserId";
    public static final String USERNAME_ATTRIBUTE = "authUsername";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    // Only guard the API paths; leave actuator and other paths alone
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            reject(response, "Missing access token");
            return;
        }

        String token = header.substring(7);

        if (!jwtService.validateAccessToken(token)) {
            reject(response, "Invalid or expired access token");
            return;
        }

        Long userId = jwtService.extractUserIdFromToken(token);

        if (userId == null) {
            reject(response, "Token does not contain a user id");
            return;
        }

        request.setAttribute(USER_ID_ATTRIBUTE, userId);
        request.setAttribute(
                USERNAME_ATTRIBUTE,
                jwtService.extractUsernameFromToken(token)
        );

        filterChain.doFilter(request, response);
    }

    private void reject(HttpServletResponse response, String message)
            throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"" + message + "\"}");
    }
}