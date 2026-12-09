package com.galewings.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class OllamaConfig {

    @Bean(name = "ollamaRestClient")
    public RestClient ollamaRestClient(RestClient.Builder builder) {
        return builder
                .baseUrl("http://localhost:11434") // Ollama API
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
