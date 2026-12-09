package com.galewings.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class CommonRestClientConfig {

    @Bean(name = "commonRestClient")
    public RestClient commonRestClient() {
        return RestClient.builder()
                .build();
    }
}
