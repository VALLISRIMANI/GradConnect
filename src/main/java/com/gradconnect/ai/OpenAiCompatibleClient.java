package com.gradconnect.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradconnect.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Talks to any provider that offers the OpenAI-style POST {base-url}/chat/completions API
 * (Groq, Gemini's compatibility endpoint, OpenRouter, Ollama...). Configured only by properties.
 * It never logs prompts, resume text or the API key.
 */
@Component
public class OpenAiCompatibleClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(OpenAiCompatibleClient.class);

    private final RestClient restClient;
    private final boolean configured;
    private final String apiKey;
    private final String model;
    private final boolean jsonMode;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiCompatibleClient(@Value("${app.ai.base-url:}") String baseUrl,
                                  @Value("${app.ai.api-key:}") String apiKey,
                                  @Value("${app.ai.model:}") String model,
                                  @Value("${app.ai.timeout-seconds:60}") int timeoutSeconds,
                                  @Value("${app.ai.json-mode:false}") boolean jsonMode) {
        this.apiKey = apiKey.trim();
        this.model = model.trim();
        this.jsonMode = jsonMode;
        this.configured = !baseUrl.isBlank() && !this.apiKey.isBlank() && !this.model.isBlank();

        // Timeouts matter: without them a stuck provider would hang our request thread forever.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(timeoutSeconds * 1000);

        String cleanBase = baseUrl.trim().replaceAll("/+$", "");
        RestClient.Builder builder = RestClient.builder().requestFactory(factory);
        if (!cleanBase.isEmpty()) builder.baseUrl(cleanBase);
        this.restClient = builder.build();
    }

    @Override
    public String chat(String systemPrompt, String userPrompt) {
        if (!configured) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "AI features are not configured on this server.");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", model);
        payload.put("temperature", 0.2);     // low = more consistent, less "creative"
        payload.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)));
        if (jsonMode) {
            payload.put("response_format", Map.of("type", "json_object"));
        }

        try {
            String body = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(String.class);
            return extractContent(body);
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            log.warn("AI provider returned HTTP {}", status);          // status only, never the body
            if (status == 429) {
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                        "The AI provider is busy or its free limit is reached. Try again later.");
            }
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "The AI provider returned an error. Please try again later.");
        } catch (RestClientException e) {
            Throwable root = e;
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            // Message = URL + I/O error text. Never the API key (it is in a header) or the resume text.
            log.warn("AI provider call failed: {} | {} | root cause: {}: {}",
                    e.getClass().getSimpleName(), e.getMessage(),
                    root.getClass().getSimpleName(), root.getMessage());
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Could not reach the AI provider. Please try again later.");
        }
    }

    private String extractContent(String body) {
        try {
            JsonNode content = mapper.readTree(body).path("choices").path(0).path("message").path("content");
            if (!content.isTextual() || content.asText().isBlank()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY, "The AI provider returned an empty answer.");
            }
            return content.asText();
        } catch (JsonProcessingException | NullPointerException e) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "The AI provider returned an unreadable answer.");
        }
    }
}