package com.example.springaidemo.client;

import com.example.springaidemo.config.KimiApiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class KimiApiClient {

    private static final Logger logger = LoggerFactory.getLogger(KimiApiClient.class);
    
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 2000;
    
    private final RestTemplate restTemplate;
    private final KimiApiProperties properties;

    public KimiApiClient(RestTemplate restTemplate, KimiApiProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    public String generateText(String prompt) throws KimiApiException {
        int attempts = 0;
        Exception lastException = null;
        
        while (attempts < MAX_RETRY_ATTEMPTS) {
            try {
                attempts++;
                logger.debug("API调用第 {} 次尝试", attempts);
                
                HttpHeaders headers = createHeaders();
                Map<String, Object> requestBody = createRequestBody(prompt);
                
                HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
                
                ResponseEntity<Map> response = restTemplate.exchange(
                        properties.getApiUrl() + "/chat/completions",
                        HttpMethod.POST,
                        request,
                        Map.class
                );
                
                String content = extractResponseContent(response.getBody());
                logger.debug("API调用成功，返回内容长度: {}", content.length());
                return content;
                
            } catch (HttpClientErrorException e) {
                throw new KimiApiException("Client error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString(), e);
            } catch (HttpServerErrorException e) {
                lastException = e;
                logger.warn("Server error (第{}次尝试): {} - {}", attempts, e.getStatusCode(), e.getResponseBodyAsString());
            } catch (ResourceAccessException e) {
                lastException = e;
                logger.warn("网络访问异常 (第{}次尝试): {}", attempts, e.getMessage());
            } catch (Exception e) {
                lastException = e;
                logger.warn("API调用异常 (第{}次尝试): {}", attempts, e.getMessage());
            }
            
            if (attempts < MAX_RETRY_ATTEMPTS) {
                try {
                    Thread.sleep(RETRY_DELAY_MS * attempts);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new KimiApiException("请求被中断", ie);
                }
            }
        }
        
        throw new KimiApiException("API调用失败，已重试 " + MAX_RETRY_ATTEMPTS + " 次: " + 
                (lastException != null ? lastException.getMessage() : "Unknown error"), lastException);
    }

    public String chat(String message) throws KimiApiException {
        return generateText(message);
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + properties.getApiKey());
        return headers;
    }

    private Map<String, Object> createRequestBody(String message) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", properties.getModel());
        
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", message);
        messages.add(userMessage);
        
        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 4096);
        
        return requestBody;
    }

    private String extractResponseContent(Map<String, Object> responseBody) throws KimiApiException {
        if (responseBody == null) {
            throw new KimiApiException("Empty response from API");
        }
        
        List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new KimiApiException("No choices in response");
        }
        
        Map<String, Object> choice = choices.get(0);
        Map<String, Object> message = (Map<String, Object>) choice.get("message");
        if (message == null) {
            throw new KimiApiException("No message in response");
        }
        
        String content = (String) message.get("content");
        if (content == null || content.isEmpty()) {
            throw new KimiApiException("Empty content in response");
        }
        
        return content;
    }
}
