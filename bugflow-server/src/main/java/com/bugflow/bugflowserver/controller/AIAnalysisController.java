package com.bugflow.bugflowserver.controller;

import com.bugflow.bugflowserver.common.Result;
import com.bugflow.bugflowserver.entity.BugAnalysis;
import com.bugflow.bugflowserver.service.AIAnalysisService;
import com.bugflow.bugflowserver.utils.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/ai")
public class AIAnalysisController {

    private final AIAnalysisService aiAnalysisService;

    private final JwtUtil jwtUtil;

    private static final Set<String> ALLOWED_ROLES = Set.of("测试人员", "开发人员", "管理员");

    public AIAnalysisController(
            AIAnalysisService aiAnalysisService,
            JwtUtil jwtUtil
    ) {
        this.aiAnalysisService = aiAnalysisService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/analyze/{bugId}")
    public Result<BugAnalysis> analyze(
            @PathVariable Long bugId,
            @RequestHeader("token") String token
    ) {
        String role = jwtUtil.getRole(token);
        if (!ALLOWED_ROLES.contains(role)) {
            return Result.error("没有权限");
        }

        BugAnalysis result = aiAnalysisService.analyze(bugId);
        if ("FAILED".equals(result.getStatus())) {
            return Result.error("AI分析失败: " + (result.getRawResult() != null ? result.getRawResult() : "未知错误"));
        }
        return Result.success(result);
    }

    @GetMapping("/analysis/{bugId}")
    public Result<BugAnalysis> getAnalysis(
            @PathVariable Long bugId,
            @RequestHeader("token") String token
    ) {
        String role = jwtUtil.getRole(token);
        if (!ALLOWED_ROLES.contains(role)) {
            return Result.error("没有权限");
        }

        return aiAnalysisService.getLatestAnalysis(bugId)
                .map(Result::success)
                .orElse(Result.error("暂无分析结果"));
    }
}