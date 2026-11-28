package com.agentic_ai.resume_analyzer.dto.request;

import com.agentic_ai.resume_analyzer.entity.InterviewSession.ExperienceLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GenerateInterviewRequest {

    @NotBlank(message = "Job role is required")
    private String jobRole;

    @NotNull(message = "Experience level is required")
    private ExperienceLevel experienceLevel;

    private List<String> technologies;

    @Min(value = 3, message = "Minimum 3 questions required")
    @Max(value = 30, message = "Maximum 30 questions allowed")
    @Builder.Default
    private Integer questionCount = 20;

    private List<String> questionTypes;

    @NotBlank(message = "Resume content is required")
    private String resumeText;
}
