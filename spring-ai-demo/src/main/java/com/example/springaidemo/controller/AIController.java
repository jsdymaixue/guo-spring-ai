package com.example.springaidemo.controller;

import com.example.springaidemo.client.KimiApiClient;
import com.example.springaidemo.client.KimiApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final KimiApiClient kimiApiClient;

    @Autowired
    public AIController(KimiApiClient kimiApiClient) {
        this.kimiApiClient = kimiApiClient;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateText(@RequestBody Map<String, String> request) {
        try {
            String prompt = request.get("prompt");
            if (prompt == null || prompt.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("PROMPT_REQUIRED", "Prompt is required"));
            }
            
            String response = kimiApiClient.generateText(prompt);
            return ResponseEntity.ok(createSuccessResponse(response));
        } catch (KimiApiException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(createErrorResponse("API_ERROR", "Error calling Kimi API: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("INTERNAL_ERROR", "Unexpected error: " + e.getMessage()));
        }
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            if (message == null || message.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("MESSAGE_REQUIRED", "Message is required"));
            }
            
            String response = kimiApiClient.chat(message);
            return ResponseEntity.ok(createSuccessResponse(response));
        } catch (KimiApiException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(createErrorResponse("API_ERROR", "Error calling Kimi API: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("INTERNAL_ERROR", "Unexpected error: " + e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(createSuccessResponse("Kimi API Service is running"));
    }

    private Map<String, Object> createSuccessResponse(String content) {
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("status", "success");
        response.put("content", content);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    private Map<String, Object> createErrorResponse(String code, String message) {
        Map<String, Object> response = new java.util.HashMap<>();
        response.put("status", "error");
        response.put("code", code);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}
