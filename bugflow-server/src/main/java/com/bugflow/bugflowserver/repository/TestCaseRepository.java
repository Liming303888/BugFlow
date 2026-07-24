package com.bugflow.bugflowserver.repository;

import com.bugflow.bugflowserver.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestCaseRepository extends JpaRepository<TestCase, Long> {

    List<TestCase> findByBugIdOrderByCreateTimeDesc(Long bugId);
}