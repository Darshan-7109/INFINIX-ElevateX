
package com.example.edupath.demo.service.ai;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class GeminiClient {

    private final RestClient restClient;
    private final JsonMapper objectMapper;
    private final String apiKey;
    private final List<String> models;

    public GeminiClient(
            JsonMapper objectMapper,
            @Value("${gemini.api-key:}") String apiKey,
            @Value("${gemini.models}") String configuredModels) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();

        JdkClientHttpRequestFactory requestFactory =
                new JdkClientHttpRequestFactory(httpClient);

        requestFactory.setReadTimeout(Duration.ofSeconds(12));

        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .requestFactory(requestFactory)
                .build();

        this.objectMapper = objectMapper;
        this.apiKey = apiKey;

        this.models = Arrays.stream(configuredModels.split(","))
                .map(String::trim)
                .filter(model -> !model.isBlank())
                .distinct()
                .toList();

        if (this.models.isEmpty()) {
            throw new IllegalStateException(
                    "No Gemini models configured."
            );
        }
    }

    public String generateText(String prompt, boolean jsonResponse) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini is not configured. Set the GEMINI_API_KEY environment variable."
            );
        }

        Map<String, Object> generationConfig = jsonResponse
                ? Map.of(
                        "temperature", 0.35,
                        "responseMimeType", "application/json",
                        "maxOutputTokens", 4096
                )
                : Map.of(
                        "temperature", 0.65,
                        "maxOutputTokens", 2048
                );

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", generationConfig
        );

        return generateWithFallback(body);
    }

    private String generateWithFallback(Map<String, Object> body) {

        Exception lastException = null;

        for (String model : models) {

            System.out.println(
                    "[Gemini] Attempting model: " + model
            );

            long startTime = System.currentTimeMillis();

            try {

                String result = callModel(model, body);

                long duration = System.currentTimeMillis() - startTime;

                System.out.println(
                        "[Gemini] Success: " + model
                                + " | " + duration + " ms"
                );

                return result;

            } catch (RestClientResponseException ex) {

                int status = ex.getStatusCode().value();
                lastException = ex;

                System.err.println(
                        "[Gemini] Model " + model
                                + " failed with HTTP " + status
                );

                // Skip models that are unavailable.
                if (status == 404) {
                    continue;
                }

                // Stop for authentication and invalid requests.
                if (!isRetryable(status)) {
                    throw new IllegalStateException(
                            "Gemini request failed with HTTP " + status
                                    + ". Check API access and request configuration.",
                            ex
                    );
                }

                System.out.println(
                        "[Gemini] Moving to next fallback model."
                );

            } catch (ResourceAccessException ex) {

                lastException = ex;

                System.err.println(
                        "[Gemini] Network/timeout error: " + model
                );

                System.out.println(
                        "[Gemini] Moving to next fallback model."
                );

            } catch (EmptyModelResponseException ex) {

                lastException = ex;

                System.err.println(
                        "[Gemini] Empty response from: " + model
                );

                System.out.println(
                        "[Gemini] Moving to next fallback model."
                );
            }
        }

        throw new IllegalStateException(
                "All configured Gemini models failed. Please try again later.",
                lastException
        );
    }

    private String callModel(
            String model,
            Map<String, Object> body) {

        JsonNode response = restClient.post()
                .uri("/v1beta/models/" + model + ":generateContent")
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(JsonNode.class);

        JsonNode textNode = response == null
                ? null
                : response.path("candidates")
                        .path(0)
                        .path("content")
                        .path("parts")
                        .path(0)
                        .path("text");

        if (textNode == null
                || textNode.isMissingNode()
                || textNode.asText().isBlank()) {

            throw new EmptyModelResponseException(
                    "Gemini returned an empty response."
            );
        }

        return textNode.asText().trim();
    }

    private boolean isRetryable(int status) {

        return status == 408
                || status == 429
                || status == 500
                || status == 502
                || status == 503
                || status == 504;
    }

    public JsonNode generateJson(String prompt) {

        String content = generateText(prompt, true)
                .replaceAll(
                        "(?s)^```(?:json)?\\s*|\\s*```$",
                        ""
                )
                .trim();

        try {

            return objectMapper.readTree(content);

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Gemini returned a response that could not be parsed.",
                    ex
            );
        }
    }

    private static class EmptyModelResponseException
            extends RuntimeException {

        public EmptyModelResponseException(String message) {
            super(message);
        }
    }
}
