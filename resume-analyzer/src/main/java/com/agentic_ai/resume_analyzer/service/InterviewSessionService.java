package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.dto.request.GenerateInterviewRequest;
import com.agentic_ai.resume_analyzer.dto.response.SessionProgressResponse;
import com.agentic_ai.resume_analyzer.dto.response.SessionResponse;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.exception.ResourceNotFoundException;
import com.agentic_ai.resume_analyzer.repository.InterviewSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class InterviewSessionService {

    private final InterviewSessionRepository sessionRepository;
    private final QuotaService quotaService;
    private final AiServiceClient aiServiceClient;

    // Concurrent map to hold SSE emitters per session
    private final Map<UUID, SseEmitter> emitters = new ConcurrentHashMap<>();

    @Transactional
    public InterviewSession createSession(User user, GenerateInterviewRequest request) {
        // Enforce quota & prevent simultaneous active sessions
        quotaService.validateUserCanGenerate(user);

        String[] techArray = request.getTechnologies() != null
                ? request.getTechnologies().toArray(new String[0])
                : new String[0];

        String[] typeArray = request.getQuestionTypes() != null
                ? request.getQuestionTypes().toArray(new String[0])
                : new String[]{"technical", "behavioral", "situational"};

        InterviewSession session = InterviewSession.builder()
                .user(user)
                .status(InterviewSession.SessionStatus.PENDING)
                .jobRole(request.getJobRole().trim())
                .experienceLevel(request.getExperienceLevel())
                .technologies(techArray)
                .questionCount(request.getQuestionCount() != null ? request.getQuestionCount() : 10)
                .questionTypes(typeArray)
                .resumeText(request.getResumeText().trim())
                .progressStage("INITIALIZING")
                .progressPercentage(10)
                .build();

        return sessionRepository.save(session);
    }

    public SseEmitter subscribeProgress(UUID sessionId, User user) {
        InterviewSession session = sessionRepository.findByIdAndUser(sessionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));

        // 30 minute timeout for SSE connection
        SseEmitter emitter = new SseEmitter(1800000L);
        emitters.put(sessionId, emitter);

        emitter.onCompletion(() -> emitters.remove(sessionId));
        emitter.onTimeout(() -> emitters.remove(sessionId));
        emitter.onError((e) -> emitters.remove(sessionId));

        // Send initial state immediately
        sendProgressUpdate(sessionId, session.getStatus(), session.getProgressStage(),
                session.getProgressPercentage(), "Session tracking connected", session.getQuestionsResult());

        return emitter;
    }

    public void sendProgressUpdate(UUID sessionId, InterviewSession.SessionStatus status, String stage,
                                   int percentage, String message, String result) {
        SseEmitter emitter = emitters.get(sessionId);
        if (emitter != null) {
            try {
                SessionProgressResponse payload = SessionProgressResponse.builder()
                        .sessionId(sessionId)
                        .status(status)
                        .stage(stage)
                        .percentage(percentage)
                        .message(message)
                        .result(result)
                        .build();

                emitter.send(SseEmitter.event()
                        .name("progress")
                        .data(payload));

                if (status == InterviewSession.SessionStatus.COMPLETED || status == InterviewSession.SessionStatus.FAILED) {
                    emitter.complete();
                    emitters.remove(sessionId);
                }
            } catch (IOException e) {
                log.warn("Failed to send SSE event to session {}: {}", sessionId, e.getMessage());
                emitters.remove(sessionId);
            }
        }
    }

    @Async
    public void processSessionAsync(UUID sessionId) {
        log.info("Starting async AI processing for session: {}", sessionId);

        InterviewSession session = sessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            log.error("Session {} not found for async processing", sessionId);
            return;
        }

        try {
            // Stage 1: Reading resume & parsing skills
            updateSessionState(session, InterviewSession.SessionStatus.PROCESSING, "PARSING_RESUME", 25,
                    "Analyzing resume structure and extracting key competencies...");

            Thread.sleep(800); // UI visual pacing

            // Stage 2: Mapping requirements
            updateSessionState(session, InterviewSession.SessionStatus.PROCESSING, "MAPPING_ROLE_REQUIREMENTS", 45,
                    "Aligning candidate background with target job role: " + session.getJobRole() + "...");

            Thread.sleep(800);

            // Stage 3: Contacting Gemini LLM
            updateSessionState(session, InterviewSession.SessionStatus.PROCESSING, "GENERATING_QUESTIONS", 70,
                    "Generating personalized questions, in-depth explanations, and follow-ups via Gemini AI...");

            var techList = session.getTechnologies() != null ? Arrays.asList(session.getTechnologies()) : null;
            var typeList = session.getQuestionTypes() != null ? Arrays.asList(session.getQuestionTypes()) : null;

            String responseJson = aiServiceClient.requestGeneration(
                    sessionId,
                    session.getResumeText(),
                    session.getJobRole(),
                    session.getExperienceLevel().name(),
                    techList,
                    session.getQuestionCount(),
                    typeList
            );

            // Stage 4: Formatting and final review
            updateSessionState(session, InterviewSession.SessionStatus.PROCESSING, "FINALIZING_PREPARATION", 90,
                    "Formatting questions and organizing category breakdowns...");

            Thread.sleep(600);

            // Completion
            session.setStatus(InterviewSession.SessionStatus.COMPLETED);
            session.setProgressStage("COMPLETED");
            session.setProgressPercentage(100);
            session.setQuestionsResult(responseJson);
            session.setCompletedAt(OffsetDateTime.now());
            sessionRepository.save(session);

            sendProgressUpdate(sessionId, InterviewSession.SessionStatus.COMPLETED, "COMPLETED", 100,
                    "Interview preparation ready!", responseJson);

            log.info("Successfully completed session: {}", sessionId);

        } catch (Exception e) {
            log.error("AI Generation failed for session {}: {}", sessionId, e.getMessage(), e);

            session.setStatus(InterviewSession.SessionStatus.FAILED);
            session.setErrorMessage(e.getMessage());
            session.setProgressStage("FAILED");
            sessionRepository.save(session);

            sendProgressUpdate(sessionId, InterviewSession.SessionStatus.FAILED, "FAILED",
                    session.getProgressPercentage(), "Generation failed: " + e.getMessage(), null);
        }
    }

    private void updateSessionState(InterviewSession session, InterviewSession.SessionStatus status,
                                    String stage, int percentage, String message) {
        session.setStatus(status);
        session.setProgressStage(stage);
        session.setProgressPercentage(percentage);
        sessionRepository.save(session);
        sendProgressUpdate(session.getId(), status, stage, percentage, message, null);
    }

    @Transactional(readOnly = true)
    public SessionResponse getSessionById(UUID sessionId, User user) {
        InterviewSession session = sessionRepository.findByIdAndUser(sessionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found"));
        return SessionResponse.fromEntity(session);
    }

    @Transactional(readOnly = true)
    public Page<SessionResponse> getUserSessions(User user, Pageable pageable) {
        return sessionRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(SessionResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public SessionProgressResponse getSessionProgress(UUID sessionId, User user) {
        InterviewSession session = sessionRepository.findByIdAndUser(sessionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found: " + sessionId));

        return SessionProgressResponse.builder()
                .sessionId(sessionId)
                .status(session.getStatus())
                .stage(session.getProgressStage())
                .percentage(session.getProgressPercentage())
                .message(session.getErrorMessage())
                .result(session.getQuestionsResult())
                .build();
    }
}
