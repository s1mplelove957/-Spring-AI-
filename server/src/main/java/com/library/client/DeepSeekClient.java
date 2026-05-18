package com.library.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class DeepSeekClient {

    @Value("${ai.deepseek.api-key:}")
    private String apiKey;

    @Value("${ai.deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${ai.deepseek.model:deepseek-chat}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String userMessage, String systemPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("DeepSeek API Key 未配置，将使用本地模式");
            return null;
        }

        try {
            String url = baseUrl + "/v1/chat/completions";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            DeepSeekRequest request = new DeepSeekRequest();
            request.setModel(model);
            request.setTemperature(0.7);
            request.setMaxTokens(2048);
            
            List<DeepSeekMessage> messages = new ArrayList<>();
            if (systemPrompt != null && !systemPrompt.isBlank()) {
                messages.add(new DeepSeekMessage("system", systemPrompt));
            }
            messages.add(new DeepSeekMessage("user", userMessage));
            request.setMessages(messages);

            HttpEntity<DeepSeekRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<DeepSeekResponse> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, DeepSeekResponse.class);

            if (response.getBody() != null && response.getBody().getChoices() != null && !response.getBody().getChoices().isEmpty()) {
                return response.getBody().getChoices().get(0).getMessage().getContent();
            }
            
            log.error("DeepSeek 返回格式异常: {}", response);
            return null;
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败", e);
            return null;
        }
    }

    @Data
    public static class DeepSeekRequest {
        private String model;
        private List<DeepSeekMessage> messages;
        private Double temperature;
        @JsonProperty("max_tokens")
        private Integer maxTokens;
    }

    @Data
    public static class DeepSeekMessage {
        private String role;
        private String content;

        public DeepSeekMessage() {}
        public DeepSeekMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }

    @Data
    public static class DeepSeekResponse {
        private List<Choice> choices;

        @Data
        public static class Choice {
            private DeepSeekMessage message;
        }
    }
}
