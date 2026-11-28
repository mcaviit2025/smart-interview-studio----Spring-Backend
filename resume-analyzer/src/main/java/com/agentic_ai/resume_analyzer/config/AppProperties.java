package com.agentic_ai.resume_analyzer.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

    private Jwt jwt = new Jwt();
    private AiService aiService = new AiService();
    private String frontendUrl = "http://localhost:5173";

    @Getter
    @Setter
    public static class Jwt {
        private String secret = "defaultSecretKeyMustBeOverriddenInEnvVariables1234567890123456";
        private long expirationMs = 86400000L;
        private long refreshExpirationMs = 604800000L;
    }

    @Getter
    @Setter
    public static class AiService {
        private String url = "http://localhost:8000";
        private String apiKey = "QCZKrQjkkQXzDIw9OhWOpmVEElczcjX/g4hGobh4jqk=";
    }
}
