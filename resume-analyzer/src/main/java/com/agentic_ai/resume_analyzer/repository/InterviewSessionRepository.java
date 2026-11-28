package com.agentic_ai.resume_analyzer.repository;

import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InterviewSessionRepository extends JpaRepository<InterviewSession, UUID> {
    Page<InterviewSession> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    List<InterviewSession> findByUserAndStatusOrderByCreatedAtDesc(User user, InterviewSession.SessionStatus status);

    @Query("SELECT COUNT(s) FROM InterviewSession s WHERE s.user = :user " +
           "AND s.status = 'COMPLETED' AND s.createdAt >= :since")
    long countCompletedSince(@Param("user") User user, @Param("since") OffsetDateTime since);

    long countByUserAndStatus(User user, InterviewSession.SessionStatus status);

    @Query("SELECT COUNT(s) FROM InterviewSession s WHERE s.user = :user " +
           "AND s.status IN ('PENDING', 'PROCESSING')")
    long countActiveByUser(@Param("user") User user);

    Optional<InterviewSession> findByIdAndUser(UUID id, User user);

    @Query("SELECT COUNT(s) FROM InterviewSession s WHERE s.createdAt >= :since")
    long countAllSince(@Param("since") OffsetDateTime since);

    long countByUser(User user);
    long countByStatus(InterviewSession.SessionStatus status);
}
