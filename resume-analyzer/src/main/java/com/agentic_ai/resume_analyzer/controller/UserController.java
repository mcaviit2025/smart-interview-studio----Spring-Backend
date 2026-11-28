package com.agentic_ai.resume_analyzer.controller;

import com.agentic_ai.resume_analyzer.dto.request.UpdateProfileRequest;
import com.agentic_ai.resume_analyzer.dto.response.ApiResponse;
import com.agentic_ai.resume_analyzer.dto.response.UserResponse;
import com.agentic_ai.resume_analyzer.dto.response.UserStatsResponse;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.service.AuthService;
import com.agentic_ai.resume_analyzer.service.QuotaService;
import com.agentic_ai.resume_analyzer.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final QuotaService quotaService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile(Authentication authentication) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        UserResponse response = userService.getUserProfile(user.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        UserResponse response = userService.updateProfile(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<UserStatsResponse>> getUserStats(Authentication authentication) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        UserStatsResponse stats = quotaService.getUserStats(user);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
