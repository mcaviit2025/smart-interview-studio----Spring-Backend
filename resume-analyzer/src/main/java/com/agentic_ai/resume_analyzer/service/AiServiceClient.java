package com.agentic_ai.resume_analyzer.service;

import com.agentic_ai.resume_analyzer.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiServiceClient {

    private final AppProperties appProperties;
    private final RestTemplate restTemplate = new RestTemplate();

    public String requestGeneration(
            UUID sessionId,
            String resumeText,
            String jobRole,
            String experienceLevel,
            List<String> technologies,
            int questionCount,
            List<String> questionTypes
    ) {
        String url = appProperties.getAiService().getUrl() + "/api/v1/analyze";
        String apiKey = appProperties.getAiService().getApiKey();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-API-Key", apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("session_id", sessionId.toString());
        requestBody.put("resume_text", resumeText);
        requestBody.put("job_role", jobRole);
        requestBody.put("experience_level", experienceLevel.toLowerCase());
        requestBody.put("technologies", technologies != null ? technologies : List.of());
        requestBody.put("question_count", questionCount);
        requestBody.put("question_types", questionTypes != null ? questionTypes : List.of("technical", "behavioral", "situational"));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);


        System.out.println("Sending generation request to AI Service for session: {}"+sessionId);
        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new RuntimeException("AI service failed with status: " + response.getStatusCode());
        }

        return response.getBody();
    }
}
