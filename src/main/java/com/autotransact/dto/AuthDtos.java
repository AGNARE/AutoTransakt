package com.autotransact.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank String login,
            @NotBlank String password
    ) {
    }

    public record LoginResponse(
            String token,
            String role,
            String fullName
    ) {
    }
}
