package com.campusmind.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Calls the chat completions endpoint of the AI provider (Groq by default). */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final JsonMapper json = JsonMapper.builder().build();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

    public AiService(@Value("${campusmind.ai.api-key}") String apiKey,
                     @Value("${campusmind.ai.base-url}") String baseUrl,
                     @Value("${campusmind.ai.model}") String model) {
        this.apiKey = apiKey.strip();
        this.baseUrl = baseUrl;
        this.model = model;
    }

    public record Message(String role, String content) { }

    public String chat(List<Message> messages, int maxTokens) {
        if (apiKey.isEmpty()) {
            throw new AiException("The AI key is not set up. Set GROQ_API_KEY and restart CampusMind.");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("max_completion_tokens", maxTokens);
        body.put("temperature", 0.3);
        if (model.contains("gpt-oss")) {
            body.put("reasoning_effort", "low");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(90))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("AI request failed: HTTP {} {}", response.statusCode(), response.body());
                throw new AiException(explain(response.statusCode()));
            }
            JsonNode choice = json.readTree(response.body()).path("choices").path(0);
            String text = choice.path("message").path("content").asString("").strip();
            if (text.isEmpty()) {
                throw new AiException("The AI returned an empty answer. Please try again.");
            }
            if ("length".equals(choice.path("finish_reason").asString(""))) {
                text += "\n\n*The answer reached its length limit. Ask a follow-up to continue.*";
            }
            return text;
        } catch (IOException e) {
            log.warn("AI request failed", e);
            throw new AiException("Could not reach the AI service. Check your internet connection and try again.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiException("The request was interrupted. Please try again.");
        } catch (AiException e) {
            throw e;
        } catch (RuntimeException e) {
            log.warn("Unexpected AI response", e);
            throw new AiException("The AI service sent an unreadable response. Please try again.");
        }
    }

    private String explain(int status) {
        return switch (status) {
            case 401, 403 -> "The AI key was rejected. Check GROQ_API_KEY.";
            case 404 -> "The AI model is not available. Set AI_MODEL to a model your account can use.";
            case 413 -> "This request is too large for the AI plan. Try a shorter question or paper.";
            case 429 -> "The AI usage limit was reached. Wait a minute and try again.";
            default -> "The AI service is unavailable right now (error " + status + "). Please try again.";
        };
    }
}
