package com.agentic_ai.resume_analyzer.controller;

import com.agentic_ai.resume_analyzer.dto.request.UpdateSettingRequest;
import com.agentic_ai.resume_analyzer.dto.response.AdminDashboardStatsResponse;
import com.agentic_ai.resume_analyzer.dto.response.ApiResponse;
import com.agentic_ai.resume_analyzer.dto.response.UserResponse;
import com.agentic_ai.resume_analyzer.entity.AppSettings;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AdminDashboardStatsResponse>> getStats() {
        AdminDashboardStatsResponse stats = adminService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserResponse> users = adminService.getAllUsers(pageRequest);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUserStatus(@PathVariable UUID id) {
        UserResponse response = adminService.toggleUserStatus(id);
        return ResponseEntity.ok(ApiResponse.success("User status updated", response));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable UUID id,
            @RequestParam User.Role role
    ) {
        UserResponse response = adminService.updateUserRole(id, role);
        return ResponseEntity.ok(ApiResponse.success("User role updated", response));
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<List<AppSettings>>> getSettings() {
        List<AppSettings> settings = adminService.getAllSettings();
        return ResponseEntity.ok(ApiResponse.success(settings));
    }

    @PutMapping("/settings/{key}")
    public ResponseEntity<ApiResponse<AppSettings>> updateSetting(
            @PathVariable String key,
            @Valid @RequestBody UpdateSettingRequest request
    ) {
        AppSettings setting = adminService.updateSetting(key, request);
        return ResponseEntity.ok(ApiResponse.success("Setting updated successfully", setting));
    }
}
