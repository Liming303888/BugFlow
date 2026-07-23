package com.bugflow.bugflowserver.service;

import com.bugflow.bugflowserver.config.AIConfig;
import com.bugflow.bugflowserver.config.DeepSeekClient;
import com.bugflow.bugflowserver.entity.Bug;
import com.bugflow.bugflowserver.entity.BugAnalysis;
import com.bugflow.bugflowserver.exception.BusinessException;
import com.bugflow.bugflowserver.repository.BugAnalysisRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AIAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(AIAnalysisService.class);

    private final BugService bugService;

    private final DeepSeekClient deepSeekClient;

    private final BugAnalysisRepository bugAnalysisRepository;

    public AIAnalysisService(
            BugService bugService,
            DeepSeekClient deepSeekClient,
            BugAnalysisRepository bugAnalysisRepository
    ) {
        this.bugService = bugService;
        this.deepSeekClient = deepSeekClient;
        this.bugAnalysisRepository = bugAnalysisRepository;
    }

    public BugAnalysis analyze(Long bugId) {
        Bug bug = bugService.findById(bugId);

        String prompt = buildPrompt(bug);

        BugAnalysis analysis = new BugAnalysis();
        analysis.setBugId(bugId);
        analysis.setStatus("PENDING");
        analysis = bugAnalysisRepository.save(analysis);

        try {
            String rawResult = deepSeekClient.analyze(prompt);
            log.info("DeepSeek raw response:\n{}", rawResult);
            analysis.setRawResult(rawResult);
            analysis.setStatus("SUCCESS");
            parseResult(rawResult, analysis);
        } catch (Exception e) {
            analysis.setStatus("FAILED");
            analysis.setRawResult(e.getMessage());
        }

        return bugAnalysisRepository.save(analysis);
    }

    public Optional<BugAnalysis> getLatestAnalysis(Long bugId) {
        return bugAnalysisRepository.findTopByBugIdOrderByCreateTimeDesc(bugId);
    }

    private String buildPrompt(Bug bug) {
        return """
你是一个 Bug 分析专家。请分析以下 Bug 信息：

标题：%s
描述：%s
当前状态：%s
优先级：%s
Bug类型：%s

请从以下维度分析：
1. 根因分析（Root Cause）—— 可能的原因
2. 修复建议（Suggestion）—— 如何修复
3. 优先级建议（Priority Suggestion）—— 建议将此 Bug 设为低/中/高优先级并说明理由
4. 总结摘要（Summary）

请用中文回答，并在每个维度前加上对应的标题（如 ## 根因分析）。
""".formatted(
                bug.getTitle(),
                bug.getDescription() != null ? bug.getDescription() : "无",
                bug.getStatus() != null ? bug.getStatus().name() : "无",
                bug.getPriority() != null ? bug.getPriority() : "无",
                bug.getType() != null ? bug.getType() : "无"
        );
    }

    private void parseResult(String raw, BugAnalysis analysis) {
        String summary = extractSection(raw, "总结摘要", "Summary");
        String reason = extractSection(raw, "根因分析", "Root Cause");
        String suggestion = extractSection(raw, "修复建议", "Suggestion");
        String priority = extractSection(raw, "优先级建议", "Priority Suggestion");

        analysis.setSummary(summary != null ? summary : raw.length() > 500 ? raw.substring(0, 500) : raw);
        analysis.setReason(reason);
        analysis.setSuggestion(suggestion);
        analysis.setPriority(priority);
    }

    private String extractSection(String text, String zhKey, String enKey) {
        String[] lines = text.split("\n");
        StringBuilder section = new StringBuilder();
        boolean inSection = false;

        for (String line : lines) {
            if (line.contains("## " + zhKey) || line.contains("## " + enKey)
                    || line.contains("### " + zhKey) || line.contains("### " + enKey)) {
                inSection = true;
                continue;
            }
            if (inSection && (line.startsWith("## ") || line.startsWith("### "))) {
                break;
            }
            if (inSection) {
                section.append(line).append("\n");
            }
        }

        String result = section.toString().trim();
        return result.isEmpty() ? null : result;
    }
}