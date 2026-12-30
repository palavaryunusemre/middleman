package com.middleman.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AuthDto {

    private AuthDto() {}

    // --- Requests ---
    public record RegisterRequest(
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @NotNull @Size(max = 255) String firstName,
            @NotBlank @NotNull @Size(max = 255) String lastName,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {}

    public record RefreshTokenRequest(@NotBlank String refreshToken) {}

    // --- Responses ---
    public record TokenResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn) {}

    public record UserResponse(Long id, String email, String role) {}
}
