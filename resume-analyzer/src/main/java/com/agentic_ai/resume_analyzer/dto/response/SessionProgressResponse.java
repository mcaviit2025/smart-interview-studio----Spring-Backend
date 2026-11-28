package com.agentic_ai.resume_analyzer.dto.response;

import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionProgressResponse {

    private UUID sessionId;
    private InterviewSession.SessionStatus status;
    private String stage;
    private Integer percentage;
    private String message;
    private String result;
}
