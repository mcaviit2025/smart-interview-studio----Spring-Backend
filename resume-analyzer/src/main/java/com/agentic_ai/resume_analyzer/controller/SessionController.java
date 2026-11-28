package com.agentic_ai.resume_analyzer.controller;

import com.agentic_ai.resume_analyzer.dto.request.GenerateInterviewRequest;
import com.agentic_ai.resume_analyzer.dto.response.ApiResponse;
import com.agentic_ai.resume_analyzer.dto.response.SessionProgressResponse;
import com.agentic_ai.resume_analyzer.dto.response.SessionResponse;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.service.AuthService;
import com.agentic_ai.resume_analyzer.service.InterviewSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final InterviewSessionService sessionService;
    private final AuthService authService;

    @PostMapping("/generate")
    public ResponseEntity<ApiResponse<SessionResponse>> generateInterview(
            Authentication authentication,
            @Valid @RequestBody GenerateInterviewRequest request
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        InterviewSession session = sessionService.createSession(user, request);

        // Trigger background AI processing
        sessionService.processSessionAsync(session.getId());

        return ResponseEntity.ok(ApiResponse.success(
                "Interview generation initiated",
                SessionResponse.fromEntity(session)
        ));
    }

    @GetMapping(value = "/stream/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamProgress(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        return sessionService.subscribeProgress(id, user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionResponse>> getSession(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        SessionResponse response = sessionService.getSessionById(id, user);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}/progress")
    public ResponseEntity<ApiResponse<SessionProgressResponse>> getSessionProgress(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        SessionProgressResponse response = sessionService.getSessionProgress(id, user);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<SessionResponse>>> getUserHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<SessionResponse> history = sessionService.getUserSessions(user, pageRequest);
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
