package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.dto.request.UpdateSettingRequest;
import com.agentic_ai.resume_analyzer.dto.response.AdminDashboardStatsResponse;
import com.agentic_ai.resume_analyzer.dto.response.UserResponse;
import com.agentic_ai.resume_analyzer.entity.AppSettings;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.exception.ResourceNotFoundException;
import com.agentic_ai.resume_analyzer.repository.AppSettingsRepository;
import com.agentic_ai.resume_analyzer.repository.InterviewSessionRepository;
import com.agentic_ai.resume_analyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final InterviewSessionRepository sessionRepository;
    private final AppSettingsRepository settingsRepository;

    @Transactional(readOnly = true)
    public AdminDashboardStatsResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByActiveTrue();
        long totalSessions = sessionRepository.count();
        long completedSessions = sessionRepository.countByStatus(InterviewSession.SessionStatus.COMPLETED);
        long failedSessions = sessionRepository.countByStatus(InterviewSession.SessionStatus.FAILED);

        OffsetDateTime startOfToday = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.DAYS);
        long generationsToday = sessionRepository.countAllSince(startOfToday);

        Map<String, String> settingsMap = new HashMap<>();
        settingsRepository.findAll().forEach(s -> settingsMap.put(s.getKey(), s.getValue()));

        return AdminDashboardStatsResponse.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .totalSessions(totalSessions)
                .completedSessions(completedSessions)
                .failedSessions(failedSessions)
                .generationsToday(generationsToday)
                .appSettings(settingsMap)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::fromEntity);
    }

    @Transactional
    public UserResponse toggleUserStatus(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setActive(!user.isActive());
        user = userRepository.save(user);
        return UserResponse.fromEntity(user);
    }

    @Transactional
    public UserResponse updateUserRole(UUID userId, User.Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        user.setRole(role);
        user = userRepository.save(user);
        return UserResponse.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public List<AppSettings> getAllSettings() {
        return settingsRepository.findAll();
    }

    @Transactional
    public AppSettings updateSetting(String key, UpdateSettingRequest request) {
        AppSettings setting = settingsRepository.findByKey(key)
                .orElse(AppSettings.builder().key(key).build());

        setting.setValue(request.getValue());
        if (request.getDescription() != null) {
            setting.setDescription(request.getDescription());
        }

        return settingsRepository.save(setting);
    }
}
