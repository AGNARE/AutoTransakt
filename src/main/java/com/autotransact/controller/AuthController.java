package com.autotransact.controller;

import com.autotransact.dto.AuthDtos.LoginRequest;
import com.autotransact.dto.AuthDtos.LoginResponse;
import com.autotransact.security.JwtService;
import com.autotransact.service.AuthService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing token");
        }
        String oldToken = authHeader.substring(7);
        Claims claims = jwtService.parseWithoutExpirationCheck(oldToken);
        String login = claims.getSubject();
        String role = claims.get("role", String.class);
        return authService.refreshToken(login, role);
    }
}
