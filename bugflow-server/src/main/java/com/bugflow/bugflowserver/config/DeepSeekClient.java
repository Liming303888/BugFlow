package com.bugflow.bugflowserver.config;

import com.bugflow.bugflowserver.entity.DeepSeekResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class DeepSeekClient {

    private final AIConfig aiConfig;

    private final RestTemplate restTemplate;

    public DeepSeekClient(AIConfig aiConfig) {
        this.aiConfig = aiConfig;
        this.restTemplate = new RestTemplate();
    }

    public String analyze(String prompt) {
        var requestBody = Map.of(
                "model", aiConfig.getModel(),
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        var headers = new org.springframework.http.HttpHeaders();
        headers.setBearerAuth(aiConfig.getApiKey());
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        var requestEntity = new org.springframework.http.HttpEntity<>(requestBody, headers);

        var response = restTemplate.postForEntity(
                aiConfig.getBaseUrl() + "/v1/chat/completions",
                requestEntity,
                DeepSeekResponse.class
        );

        if (response.getBody() == null || response.getBody().getChoices() == null
                || response.getBody().getChoices().isEmpty()) {
            throw new RuntimeException("DeepSeek API returned empty response");
        }

        return response.getBody().getChoices().get(0).getMessage().getContent();
    }
}