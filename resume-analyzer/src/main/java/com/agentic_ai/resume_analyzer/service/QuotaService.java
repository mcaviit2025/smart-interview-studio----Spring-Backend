package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.dto.response.UserStatsResponse;
import com.agentic_ai.resume_analyzer.entity.AppSettings;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.exception.DuplicateActiveSessionException;
import com.agentic_ai.resume_analyzer.exception.QuotaExceededException;
import com.agentic_ai.resume_analyzer.repository.AppSettingsRepository;
import com.agentic_ai.resume_analyzer.repository.InterviewSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuotaService {

    private final InterviewSessionRepository sessionRepository;
    private final AppSettingsRepository settingsRepository;

    public long getDailyLimit() {
        return settingsRepository.findByKey("daily_generation_limit")
                .map(AppSettings::getValue)
                .map(Long::parseLong)
                .orElse(1L); // Default is 1 successful generation per user per day
    }

    public OffsetDateTime getStartOfTodayUtc() {
        return OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.DAYS);
    }

    public OffsetDateTime getNextResetTimeUtc() {
        return getStartOfTodayUtc().plusDays(1);
    }

    @Transactional(readOnly = true)
    public void validateUserCanGenerate(User user) {
        // Prevent simultaneous submissions: check active (PENDING or PROCESSING) sessions
        long activeCount = sessionRepository.countActiveByUser(user);
        if (activeCount > 0) {
            throw new DuplicateActiveSessionException("You already have an active interview preparation in progress. Please wait for it to complete.");
        }

        // Check daily successful generation quota
        long limit = getDailyLimit();
        long usedToday = sessionRepository.countCompletedSince(user, getStartOfTodayUtc());

        if (usedToday >= limit) {
            throw new QuotaExceededException(
                    String.format("You have reached your daily limit of %d interview generation(s). Quota resets at midnight UTC.", limit)
            );
        }
    }

    @Transactional(readOnly = true)
    public UserStatsResponse getUserStats(User user) {
        long totalSessions = sessionRepository.countByUser(user);
        long limit = getDailyLimit();
        long usedToday = sessionRepository.countCompletedSince(user, getStartOfTodayUtc());
        long completedTotal = sessionRepository.countByUserAndStatus(
                user,
                InterviewSession.SessionStatus.COMPLETED
        );

        return UserStatsResponse.builder()
                .totalSessions(totalSessions)
                .completedSessions(completedTotal)
                .dailyGenerationsUsed(usedToday)
                .dailyGenerationLimit(limit)
                .canGenerateToday(usedToday < limit)
                .quotaResetAt(getNextResetTimeUtc())
                .build();
    }
}
