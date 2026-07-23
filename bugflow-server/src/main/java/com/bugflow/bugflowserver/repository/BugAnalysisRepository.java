package com.bugflow.bugflowserver.repository;

import com.bugflow.bugflowserver.entity.BugAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BugAnalysisRepository extends JpaRepository<BugAnalysis, Long> {

    Optional<BugAnalysis> findTopByBugIdOrderByCreateTimeDesc(Long bugId);
}