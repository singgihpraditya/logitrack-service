package com.example.logitrack.controller;

import com.example.logitrack.dto.request.LoginRequest;
import com.example.logitrack.dto.request.RegisterRequest;
import com.example.logitrack.dto.response.ApiResponse;
import com.example.logitrack.dto.response.LoginResponse;
import com.example.logitrack.entity.User;
import com.example.logitrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Login dan registrasi user")
public class AuthController {

    private final AuthService authService;

    /**
     * Login dengan username & password, mendapatkan JWT token.
     * Endpoint ini PUBLIC (tidak perlu token).
     */
    @PostMapping("/login")
    @Operation(summary = "Login", description = "Autentikasi user dan dapatkan JWT token")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login berhasil", response));
    }

    /**
     * Register user baru. Hanya ADMIN yang bisa.
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Register", description = "Daftarkan user baru (hanya ADMIN)")
    public ResponseEntity<ApiResponse<String>> register(@RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return ResponseEntity.ok(ApiResponse.ok(
                "User '" + user.getUsername() + "' berhasil didaftarkan dengan role " + user.getRole(),
                null));
    }
}
