package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.dto.request.UpdateProfileRequest;
import com.agentic_ai.resume_analyzer.dto.response.UserResponse;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.exception.ResourceNotFoundException;
import com.agentic_ai.resume_analyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getUserProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return UserResponse.fromEntity(user);
    }

    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setName(request.getName().trim());
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl().trim());
        }

        user = userRepository.save(user);
        return UserResponse.fromEntity(user);
    }
}
