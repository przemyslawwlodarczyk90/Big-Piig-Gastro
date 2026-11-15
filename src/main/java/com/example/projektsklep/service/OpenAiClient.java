package com.example.projektsklep.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Minimalny klient Chat Completions; nie wymaga zewnetrznej biblioteki SDK. */
@Component
public class OpenAiClient {

    private final RestClient rest;
    private final String apiKey;
    private final String model;
    private final int maxTokens;

    @Autowired
    public OpenAiClient(@Value("${openai.api.key:}") String apiKey,
                        @Value("${openai.api.base-url:https://api.openai.com/v1}") String baseUrl,
                        @Value("${openai.api.model:gpt-5.6-terra}") String model,
                        @Value("${openai.api.max-tokens:1500}") int maxTokens) {
        this(clientBuilder(baseUrl), apiKey, model, maxTokens);
    }

    OpenAiClient(RestClient.Builder builder, String apiKey, String model, int maxTokens) {
        this.rest = builder.build();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.maxTokens = maxTokens;
    }

    private static RestClient.Builder clientBuilder(String baseUrl) {
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory);
    }

    public String complete(String prompt) {
        if (apiKey.isEmpty()) {
            throw new IllegalStateException("Brak klucza OPENAI_API_KEY");
        }
        JsonNode response = rest.post().uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", model,
                        "max_completion_tokens", maxTokens,
                        "messages", List.of(Map.of("role", "user", "content", prompt))))
                .retrieve()
                .body(JsonNode.class);
        String text = response == null ? "" : response.path("choices").path(0).path("message").path("content").asText("");
        if (text.isBlank()) {
            throw new IllegalStateException("Pusta odpowiedz OpenAI");
        }
        return text;
    }
}
