package com.agentic_ai.resume_analyzer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatsResponse {

    private long totalSessions;
    private long completedSessions;
    private long dailyGenerationsUsed;
    private long dailyGenerationLimit;
    private boolean canGenerateToday;
    private OffsetDateTime quotaResetAt;
}
