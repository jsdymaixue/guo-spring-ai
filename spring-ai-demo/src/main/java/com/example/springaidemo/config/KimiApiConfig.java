package com.example.springaidemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class KimiApiConfig {

    @Value("${spring.ai.kimi.api-key}")
    private String apiKey;

    @Value("${spring.ai.kimi.api-url}")
    private String apiUrl;

    @Value("${spring.ai.kimi.chat.model}")
    private String model;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public KimiApiProperties kimiApiProperties() {
        return new KimiApiProperties(apiKey, apiUrl, model);
    }
}
