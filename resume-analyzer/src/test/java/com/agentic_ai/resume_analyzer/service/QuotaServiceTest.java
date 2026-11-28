package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.dto.response.UserStatsResponse;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.repository.AppSettingsRepository;
import com.agentic_ai.resume_analyzer.repository.InterviewSessionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuotaServiceTest {

    @Mock
    private InterviewSessionRepository sessionRepository;

    @Mock
    private AppSettingsRepository settingsRepository;

    @InjectMocks
    private QuotaService quotaService;

    @Test
    void getUserStatsCountsCompletedSessionsWithoutAnOutOfRangeDate() {
        User user = User.builder().name("Test User").email("test@example.com").build();
        when(sessionRepository.countByUser(user)).thenReturn(5L);
        when(sessionRepository.countCompletedSince(eq(user), any(OffsetDateTime.class))).thenReturn(1L);
        when(sessionRepository.countByUserAndStatus(user, InterviewSession.SessionStatus.COMPLETED))
                .thenReturn(4L);
        when(settingsRepository.findByKey("daily_generation_limit")).thenReturn(Optional.empty());

        UserStatsResponse stats = quotaService.getUserStats(user);

        assertEquals(5L, stats.getTotalSessions());
        assertEquals(4L, stats.getCompletedSessions());
        assertEquals(1L, stats.getDailyGenerationsUsed());
        verify(sessionRepository, never()).countCompletedSince(user, OffsetDateTime.MIN);
    }
}
