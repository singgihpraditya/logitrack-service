package com.example.logitrack.service;

import com.example.logitrack.dto.request.LoginRequest;
import com.example.logitrack.dto.request.RegisterRequest;
import com.example.logitrack.dto.response.LoginResponse;
import com.example.logitrack.entity.User;
import com.example.logitrack.exception.BusinessException;
import com.example.logitrack.repository.UserRepository;
import com.example.logitrack.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    /**
     * Login: autentikasi username/password, lalu generate JWT token.
     */
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        String username = authentication.getName();
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String token = jwtUtil.generateToken(username, roles);
        log.info("Login berhasil untuk user '{}'", username);

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .username(username)
                .role(roles.isEmpty() ? "" : roles.get(0))
                .build();
    }

    /**
     * Register user baru. Hanya ADMIN yang bisa memanggil endpoint ini (dikontrol di controller).
     */
    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username '" + request.getUsername() + "' sudah digunakan");
        }

        String role = request.getRole();
        if (role == null || (!role.equals("ROLE_ADMIN") && !role.equals("ROLE_USER"))) {
            role = "ROLE_USER";
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .enabled(true)
                .build();

        User saved = userRepository.save(user);
        log.info("User baru '{}' berhasil didaftarkan dengan role '{}'", saved.getUsername(), saved.getRole());
        return saved;
    }
}
