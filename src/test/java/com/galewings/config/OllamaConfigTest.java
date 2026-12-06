package com.galewings.config;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class OllamaConfigTest {
    OllamaConfig ollamaConfig = new OllamaConfig();

    @Test
    void testOllamaRestClient() {
        RestClient result = ollamaConfig.ollamaRestClient();
        Assertions.assertNotNull(result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme