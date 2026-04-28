package com.example.springaidemo.config;

public class KimiApiProperties {
    private final String apiKey;
    private final String apiUrl;
    private final String model;

    public KimiApiProperties(String apiKey, String apiUrl, String model) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getModel() {
        return model;
    }
}
