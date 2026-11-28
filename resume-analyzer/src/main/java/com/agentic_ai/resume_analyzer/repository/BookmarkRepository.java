package com.agentic_ai.resume_analyzer.repository;

import com.agentic_ai.resume_analyzer.entity.Bookmark;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, UUID> {
    List<Bookmark> findByUserOrderByCreatedAtDesc(User user);
    Optional<Bookmark> findByUserAndSessionAndQuestionIndex(User user, InterviewSession session, Integer questionIndex);
    boolean existsByUserAndSessionAndQuestionIndex(User user, InterviewSession session, Integer questionIndex);
    void deleteByUserAndSessionAndQuestionIndex(User user, InterviewSession session, Integer questionIndex);
    List<Bookmark> findByUserAndSession(User user, InterviewSession session);
}
