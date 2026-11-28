package com.agentic_ai.resume_analyzer.dto.response;

import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {

    private UUID id;
    private InterviewSession.SessionStatus status;
    private String jobRole;
    private InterviewSession.ExperienceLevel experienceLevel;
    private List<String> technologies;
    private Integer questionCount;
    private List<String> questionTypes;
    private String resumeText;
    private String questionsResult;
    private String errorMessage;
    private String progressStage;
    private Integer progressPercentage;
    private OffsetDateTime createdAt;
    private OffsetDateTime completedAt;

    public static SessionResponse fromEntity(InterviewSession session) {
        if (session == null) return null;
        return SessionResponse.builder()
                .id(session.getId())
                .status(session.getStatus())
                .jobRole(session.getJobRole())
                .experienceLevel(session.getExperienceLevel())
                .technologies(session.getTechnologies() != null ? Arrays.asList(session.getTechnologies()) : List.of())
                .questionCount(session.getQuestionCount())
                .questionTypes(session.getQuestionTypes() != null ? Arrays.asList(session.getQuestionTypes()) : List.of())
                .resumeText(session.getResumeText())
                .questionsResult(session.getQuestionsResult())
                .errorMessage(session.getErrorMessage())
                .progressStage(session.getProgressStage())
                .progressPercentage(session.getProgressPercentage())
                .createdAt(session.getCreatedAt())
                .completedAt(session.getCompletedAt())
                .build();
    }
}
