package com.bugflow.bugflowserver.controller;

import com.bugflow.bugflowserver.common.Result;
import com.bugflow.bugflowserver.entity.TestSuggestion;
import com.bugflow.bugflowserver.service.AITestService;
import com.bugflow.bugflowserver.utils.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/ai")
public class AITestController {

    private final AITestService aiTestService;

    private final JwtUtil jwtUtil;

    private static final Set<String> ALLOWED_ROLES = Set.of("测试人员", "开发人员", "管理员");

    public AITestController(
            AITestService aiTestService,
            JwtUtil jwtUtil
    ) {
        this.aiTestService = aiTestService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/test-suggestion/{bugId}")
    public Result<TestSuggestion> generate(
            @PathVariable Long bugId,
            @RequestHeader("token") String token
    ) {
        String role = jwtUtil.getRole(token);
        if (!ALLOWED_ROLES.contains(role)) {
            return Result.error("没有权限");
        }

        TestSuggestion result = aiTestService.generate(bugId);
        if ("FAILED".equals(result.getStatus())) {
            return Result.error("测试用例生成失败: " + (result.getRawResult() != null ? result.getRawResult() : "未知错误"));
        }
        return Result.success(result);
    }

    @GetMapping("/test-suggestion/{bugId}")
    public Result<TestSuggestion> getSuggestion(
            @PathVariable Long bugId,
            @RequestHeader("token") String token
    ) {
        String role = jwtUtil.getRole(token);
        if (!ALLOWED_ROLES.contains(role)) {
            return Result.error("没有权限");
        }

        return aiTestService.getLatestSuggestion(bugId)
                .map(Result::success)
                .orElse(Result.error("暂无测试建议"));
    }
}