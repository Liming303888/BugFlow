package com.bugflow.bugflowserver.service;

import com.bugflow.bugflowserver.entity.TestCase;
import com.bugflow.bugflowserver.repository.TestCaseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestCaseService {

    private final TestCaseRepository testCaseRepository;

    public TestCaseService(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    public List<TestCase> findByBugId(Long bugId) {
        return testCaseRepository.findByBugIdOrderByCreateTimeDesc(bugId);
    }

    public TestCase save(TestCase testCase) {
        return testCaseRepository.save(testCase);
    }

    public TestCase updateStatus(Long id, String status) {
        TestCase tc = testCaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("测试用例不存在"));
        tc.setStatus(status);
        return testCaseRepository.save(tc);
    }
}