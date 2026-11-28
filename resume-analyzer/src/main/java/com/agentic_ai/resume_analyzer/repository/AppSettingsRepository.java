package com.agentic_ai.resume_analyzer.repository;

import com.agentic_ai.resume_analyzer.entity.AppSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppSettingsRepository extends JpaRepository<AppSettings, String> {
    Optional<AppSettings> findByKey(String key);
}
