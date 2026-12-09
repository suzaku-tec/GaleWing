package com.galewings.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class OllamaClient {

    private final RestClient ollamaRestClient;
    private final ObjectMapper objectMapper;

    @Autowired
    public OllamaClient(@Qualifier("ollamaRestClient") RestClient ollamaRestClient, ObjectMapper objectMapper) {
        this.ollamaRestClient = ollamaRestClient;
        this.objectMapper = objectMapper;
    }

    public String generate(String prompt, String model) {
        String response = ollamaRestClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("model", model, "prompt", prompt))
                .retrieve()
                .body(String.class);
        try {
            JsonNode root = objectMapper.readTree(response);

            if (root.has("response")) {
                return root.get("response").asText();
            }

            return "";
        } catch (Exception e) {
            throw new IllegalStateException("Ollamaの応答を解析できませんでした。", e);
        }
    }

}
