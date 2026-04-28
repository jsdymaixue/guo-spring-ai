package com.example.springaidemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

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
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);
        factory.setReadTimeout(120000);
        
        return new RestTemplateBuilder()
                .requestFactory(() -> factory)
                .setConnectTimeout(Duration.ofSeconds(30))
                .setReadTimeout(Duration.ofSeconds(120))
                .build();
    }

    @Bean
    public KimiApiProperties kimiApiProperties() {
        return new KimiApiProperties(apiKey, apiUrl, model);
    }
}
