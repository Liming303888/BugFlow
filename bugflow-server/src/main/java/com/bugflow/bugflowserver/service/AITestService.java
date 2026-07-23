package com.bugflow.bugflowserver.service;

import com.bugflow.bugflowserver.config.DeepSeekClient;
import com.bugflow.bugflowserver.entity.Bug;
import com.bugflow.bugflowserver.entity.TestSuggestion;
import com.bugflow.bugflowserver.repository.TestSuggestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AITestService {

    private static final Logger log = LoggerFactory.getLogger(AITestService.class);

    private final BugService bugService;

    private final DeepSeekClient deepSeekClient;

    private final TestSuggestionRepository testSuggestionRepository;

    public AITestService(
            BugService bugService,
            DeepSeekClient deepSeekClient,
            TestSuggestionRepository testSuggestionRepository
    ) {
        this.bugService = bugService;
        this.deepSeekClient = deepSeekClient;
        this.testSuggestionRepository = testSuggestionRepository;
    }

    public TestSuggestion generate(Long bugId) {
        Bug bug = bugService.findById(bugId);

        String prompt = buildPrompt(bug);

        TestSuggestion suggestion = new TestSuggestion();
        suggestion.setBugId(bugId);
        suggestion.setStatus("PENDING");
        suggestion = testSuggestionRepository.save(suggestion);

        try {
            String rawResult = deepSeekClient.analyze(prompt);
            log.info("DeepSeek raw response for test suggestion:\n{}", rawResult);
            suggestion.setRawResult(rawResult);
            suggestion.setStatus("SUCCESS");
            parseResult(rawResult, suggestion);
        } catch (Exception e) {
            suggestion.setStatus("FAILED");
            suggestion.setRawResult(e.getMessage());
        }

        return testSuggestionRepository.save(suggestion);
    }

    public Optional<TestSuggestion> getLatestSuggestion(Long bugId) {
        return testSuggestionRepository.findTopByBugIdOrderByCreateTimeDesc(bugId);
    }

    private String buildPrompt(Bug bug) {
        return """
你是一个软件测试专家，请根据以下Bug生成测试建议：

标题：%s
描述：%s
优先级：%s
类型：%s

请从以下维度回答：
1. 测试目标（Summary）—— 需要验证什么
2. 测试用例（Test Cases）—— 具体的测试步骤和预期结果
3. 测试策略（Test Strategy）—— 测试方法建议（功能测试、集成测试等）
4. 边界情况（Edge Cases）—— 需要考虑的边界条件和异常场景

请用中文回答，并在每个维度前加上对应的标题（如 ## 测试目标）。
""".formatted(
                bug.getTitle(),
                bug.getDescription() != null ? bug.getDescription() : "无",
                bug.getPriority() != null ? bug.getPriority() : "无",
                bug.getType() != null ? bug.getType() : "无"
        );
    }

    private void parseResult(String raw, TestSuggestion suggestion) {
        String summary = extractSection(raw, "测试目标", "Summary");
        String testCases = extractSection(raw, "测试用例", "Test Cases");
        String testStrategy = extractSection(raw, "测试策略", "Test Strategy");
        String edgeCases = extractSection(raw, "边界情况", "Edge Cases");

        suggestion.setSummary(summary != null ? summary : raw.length() > 500 ? raw.substring(0, 500) : raw);
        suggestion.setTestCases(testCases);
        suggestion.setTestStrategy(testStrategy);
        suggestion.setEdgeCases(edgeCases);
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