package com.mobileshop.backend.Service.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Service
public class GroqService {

    private final RestClient client;

    public GroqService(@Value("${groq.api.key}") String apiKey) {
        this.client = RestClient.builder()
                .baseUrl("https://api.groq.com/openai/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey.trim())
                .build();
    }

    public String chat(String userMessage) {
        return chat(List.of(Map.of("role", "user", "content", userMessage)));
    }

    @SuppressWarnings("unchecked")
    public String chat(List<Map<String, String>> messages) {
        Map<String, Object> body = Map.of(
                "model", "openai/gpt-oss-120b",
                "messages", messages
        );

        Map<?, ?> response = client.post()
                .uri("/chat/completions")
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("choices") == null) {
            throw new IllegalStateException("Empty response from Groq API");
        }

        var choices = (List<Map<String, Object>>) response.get("choices");
        if (choices.isEmpty()) {
            throw new IllegalStateException("No choices returned from Groq API");
        }

        var message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }
}