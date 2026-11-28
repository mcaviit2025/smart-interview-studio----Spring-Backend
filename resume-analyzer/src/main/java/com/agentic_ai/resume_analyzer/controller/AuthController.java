package com.agentic_ai.resume_analyzer.controller;

import com.agentic_ai.resume_analyzer.dto.request.LoginRequest;
import com.agentic_ai.resume_analyzer.dto.request.RefreshTokenRequest;
import com.agentic_ai.resume_analyzer.dto.request.RegisterRequest;
import com.agentic_ai.resume_analyzer.dto.response.ApiResponse;
import com.agentic_ai.resume_analyzer.dto.response.AuthResponse;
import com.agentic_ai.resume_analyzer.dto.response.UserResponse;
import com.agentic_ai.resume_analyzer.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Registration successful", response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        var user = authService.getCurrentAuthenticatedUser(authentication);
        return ResponseEntity.ok(ApiResponse.success(UserResponse.fromEntity(user)));
    }
}
