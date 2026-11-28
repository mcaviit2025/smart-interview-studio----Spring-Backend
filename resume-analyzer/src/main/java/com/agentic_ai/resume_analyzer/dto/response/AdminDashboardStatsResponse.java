package com.agentic_ai.resume_analyzer.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardStatsResponse {

    private long totalUsers;
    private long activeUsers;
    private long totalSessions;
    private long completedSessions;
    private long failedSessions;
    private long generationsToday;
    private Map<String, String> appSettings;
}
