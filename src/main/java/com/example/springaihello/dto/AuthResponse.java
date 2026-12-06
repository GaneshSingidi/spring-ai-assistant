package com.example.springaihello.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {
}
