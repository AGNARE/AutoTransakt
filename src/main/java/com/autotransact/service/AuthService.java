package com.autotransact.service;

import com.autotransact.dto.AuthDtos.LoginRequest;
import com.autotransact.dto.AuthDtos.LoginResponse;
import com.autotransact.exception.AppException;
import com.autotransact.repository.AppUserRepository;
import com.autotransact.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository appUserRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       AppUserRepository appUserRepository,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.appUserRepository = appUserRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login(), request.password())
        );
        var user = appUserRepository.findByLoginAndActiveTrue(request.login())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Неверные учетные данные"));
        String token = jwtService.generateToken(user.getLogin(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getFullName());
    }

    public LoginResponse refreshToken(String login, String role) {
        var user = appUserRepository.findByLoginAndActiveTrue(login)
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Пользователь не найден или заблокирован"));
        
        // Ensure the role hasn't changed or is still valid
        if (!user.getRole().name().equals(role)) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Роль пользователя изменилась");
        }

        String newToken = jwtService.generateToken(user.getLogin(), user.getRole().name());
        return new LoginResponse(newToken, user.getRole().name(), user.getFullName());
    }
}
