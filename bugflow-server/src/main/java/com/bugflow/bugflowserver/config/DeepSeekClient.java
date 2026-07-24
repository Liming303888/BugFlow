package com.bugflow.bugflowserver.config;

import com.bugflow.bugflowserver.entity.DeepSeekResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class DeepSeekClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekClient.class);

    private final AIConfig aiConfig;

    private final RestTemplate restTemplate;

    public DeepSeekClient(AIConfig aiConfig) {
        this.aiConfig = aiConfig;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(aiConfig.getTimeout() * 1000);
        factory.setReadTimeout(aiConfig.getTimeout() * 1000);
        this.restTemplate = new RestTemplate(factory);
    }

    public String analyze(String prompt) {
        String model = aiConfig.getModel();
        String apiKey = aiConfig.getApiKey();
        String url = aiConfig.getBaseUrl() + "/v1/chat/completions";

        log.info("DeepSeek request: url={}, model={}, apiKeyPresent={}",
                url, model, apiKey != null && !apiKey.isEmpty());

        var requestBody = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );

        var headers = new org.springframework.http.HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        var requestEntity = new org.springframework.http.HttpEntity<>(requestBody, headers);

        var response = restTemplate.postForEntity(url, requestEntity, DeepSeekResponse.class);

        if (response.getBody() == null || response.getBody().getChoices() == null
                || response.getBody().getChoices().isEmpty()) {
            throw new RuntimeException("DeepSeek API returned empty response");
        }

        String content = response.getBody().getChoices().get(0).getMessage().getContent();
        log.info("DeepSeek response length: {}", content.length());
        return content;
    }
}