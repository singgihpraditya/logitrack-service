package com.example.logitrack.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private final String token;
    private final String tokenType;
    private final long expiresIn; // milliseconds
    private final String username;
    private final String role;
}
