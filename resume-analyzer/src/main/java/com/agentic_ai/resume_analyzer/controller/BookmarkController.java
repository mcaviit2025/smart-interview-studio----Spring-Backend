package com.agentic_ai.resume_analyzer.controller;

import com.agentic_ai.resume_analyzer.dto.response.ApiResponse;
import com.agentic_ai.resume_analyzer.entity.User;
import com.agentic_ai.resume_analyzer.service.AuthService;
import com.agentic_ai.resume_analyzer.service.BookmarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;
    private final AuthService authService;

    @PostMapping("/toggle/{sessionId}/{questionIndex}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleBookmark(
            @PathVariable UUID sessionId,
            @PathVariable int questionIndex,
            Authentication authentication
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        boolean bookmarked = bookmarkService.toggleBookmark(user, sessionId, questionIndex);
        return ResponseEntity.ok(ApiResponse.success(
                bookmarked ? "Question bookmarked" : "Bookmark removed",
                Map.of("sessionId", sessionId, "questionIndex", questionIndex, "bookmarked", bookmarked)
        ));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<List<Integer>>> getBookmarks(
            @PathVariable UUID sessionId,
            Authentication authentication
    ) {
        User user = authService.getCurrentAuthenticatedUser(authentication);
        List<Integer> indices = bookmarkService.getBookmarkedQuestionIndices(user, sessionId);
        return ResponseEntity.ok(ApiResponse.success(indices));
    }
}
