package com.bugflow.bugflowserver.repository;

import com.bugflow.bugflowserver.entity.TestSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TestSuggestionRepository extends JpaRepository<TestSuggestion, Long> {

    Optional<TestSuggestion> findTopByBugIdOrderByCreateTimeDesc(Long bugId);
}