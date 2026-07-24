package com.bugflow.bugflowserver.controller;

import com.bugflow.bugflowserver.common.Result;
import com.bugflow.bugflowserver.entity.TestCase;
import com.bugflow.bugflowserver.service.TestCaseService;
import com.bugflow.bugflowserver.utils.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-case")
public class TestCaseController {

    private final TestCaseService testCaseService;

    private final JwtUtil jwtUtil;

    public TestCaseController(
            TestCaseService testCaseService,
            JwtUtil jwtUtil
    ) {
        this.testCaseService = testCaseService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/{bugId}")
    public Result<List<TestCase>> getByBugId(@PathVariable Long bugId) {
        return Result.success(testCaseService.findByBugId(bugId));
    }

    @PostMapping
    public Result<TestCase> create(
            @RequestHeader("token") String token,
            @RequestBody TestCase testCase
    ) {
        String username = jwtUtil.getUsername(token);
        testCase.setCreator(username);
        return Result.success(testCaseService.save(testCase));
    }

    @PutMapping("/{id}/status")
    public Result<TestCase> updateStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        return Result.success(testCaseService.updateStatus(id, status));
    }
}