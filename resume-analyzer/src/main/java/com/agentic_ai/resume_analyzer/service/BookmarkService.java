package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.entity.Bookmark;
import com.agentic_ai.resume_analyzer.entity.InterviewSession;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.exception.ResourceNotFoundException;
import com.agentic_ai.resume_analyzer.repository.BookmarkRepository;
import com.agentic_ai.resume_analyzer.repository.InterviewSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final InterviewSessionRepository sessionRepository;

    @Transactional
    public boolean toggleBookmark(User user, UUID sessionId, int questionIndex) {
        InterviewSession session = sessionRepository.findByIdAndUser(sessionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        if (bookmarkRepository.existsByUserAndSessionAndQuestionIndex(user, session, questionIndex)) {
            bookmarkRepository.deleteByUserAndSessionAndQuestionIndex(user, session, questionIndex);
            return false; // Removed
        } else {
            Bookmark bookmark = Bookmark.builder()
                    .user(user)
                    .session(session)
                    .questionIndex(questionIndex)
                    .build();
            bookmarkRepository.save(bookmark);
            return true; // Added
        }
    }

    @Transactional(readOnly = true)
    public List<Integer> getBookmarkedQuestionIndices(User user, UUID sessionId) {
        InterviewSession session = sessionRepository.findByIdAndUser(sessionId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        return bookmarkRepository.findByUserAndSession(user, session)
                .stream()
                .map(Bookmark::getQuestionIndex)
                .toList();
    }
}
