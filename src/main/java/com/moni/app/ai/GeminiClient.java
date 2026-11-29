package com.moni.app.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

/** Makes the small Gemini requests used by Moni without blocking the JavaFX thread. */
public final class GeminiClient implements AiDialogueProvider {
    public static final String MODEL = "gemini-3.5-flash-lite";
    private static final Duration CONNECTION_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration DIALOGUE_TIMEOUT = Duration.ofSeconds(5);
    private static final URI MODEL_ENDPOINT = URI.create(
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL
    );
    private static final URI GENERATE_ENDPOINT = URI.create(
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + MODEL
                    + ":generateContent"
    );

    private final HttpClient httpClient;

    public GeminiClient() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECTION_TIMEOUT)
                .build();
    }

    public CompletableFuture<String> testConnection(String apiKey) {
        String checkedKey = Objects.requireNonNull(apiKey, "apiKey must not be null").strip();
        if (checkedKey.isEmpty()) {
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("저장된 Gemini API 키가 없습니다.")
            );
        }

        HttpRequest request = HttpRequest.newBuilder(MODEL_ENDPOINT)
                .timeout(CONNECTION_TIMEOUT)
                .header("x-goog-api-key", checkedKey)
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .orTimeout(CONNECTION_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                .thenApply(response -> {
                    int status = response.statusCode();
                    if (status == 200) {
                        return "Gemini API 연결 성공";
                    }
                    if (status == 400 || status == 401 || status == 403) {
                        throw new CompletionException(
                                new IllegalArgumentException("API_KEY_INVALID HTTP " + status)
                        );
                    }
                    if (status == 429) {
                        throw new CompletionException(
                                new IllegalStateException("quota HTTP 429")
                        );
                    }
                    throw new CompletionException(
                            new IllegalStateException("Gemini HTTP " + status)
                    );
                });
    }

    @Override
    public CompletableFuture<String> generate(
            String apiKey,
            String systemPrompt,
            String situationPrompt
    ) {
        String checkedKey = requireText(apiKey, "apiKey");
        String checkedSystemPrompt = requireText(systemPrompt, "systemPrompt");
        String checkedSituationPrompt = requireText(situationPrompt, "situationPrompt");
        HttpRequest request = HttpRequest.newBuilder(GENERATE_ENDPOINT)
                .timeout(DIALOGUE_TIMEOUT)
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", checkedKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        createGenerateRequest(checkedSystemPrompt, checkedSituationPrompt)
                ))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .orTimeout(DIALOGUE_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                .thenApply(response -> {
                    int status = response.statusCode();
                    if (status == 200) {
                        return parseDialogueResponse(response.body());
                    }
                    if (status == 400 || status == 401 || status == 403) {
                        throw new CompletionException(
                                new IllegalArgumentException("API_KEY_INVALID HTTP " + status)
                        );
                    }
                    if (status == 429) {
                        throw new CompletionException(
                                new IllegalStateException("quota HTTP 429")
                        );
                    }
                    throw new CompletionException(
                            new IllegalStateException("Gemini HTTP " + status)
                    );
                });
    }

    static String createGenerateRequest(String systemPrompt, String situationPrompt) {
        return """
                {
                  "system_instruction": {
                    "parts": [{"text": %s}]
                  },
                  "contents": [{
                    "role": "user",
                    "parts": [{"text": %s}]
                  }]
                }
                """.formatted(toJsonString(systemPrompt), toJsonString(situationPrompt));
    }

    static String parseDialogueResponse(String json) {
        String checkedJson = requireText(json, "json");
        int candidates = checkedJson.indexOf("\"candidates\"");
        int textKey = checkedJson.indexOf("\"text\"", Math.max(candidates, 0));
        if (candidates < 0 || textKey < 0) {
            throw new IllegalStateException("Gemini response does not contain dialogue text");
        }
        int colon = checkedJson.indexOf(':', textKey + 6);
        if (colon < 0) {
            throw new IllegalStateException("Gemini response text is malformed");
        }
        int quote = colon + 1;
        while (quote < checkedJson.length() && Character.isWhitespace(checkedJson.charAt(quote))) {
            quote++;
        }
        if (quote >= checkedJson.length() || checkedJson.charAt(quote) != '"') {
            throw new IllegalStateException("Gemini response text is not a JSON string");
        }
        return readJsonString(checkedJson, quote + 1);
    }

    private static String toJsonString(String value) {
        StringBuilder result = new StringBuilder(value.length() + 2).append('"');
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (character < 0x20) {
                        result.append("\\u%04X".formatted((int) character));
                    } else {
                        result.append(character);
                    }
                }
            }
        }
        return result.append('"').toString();
    }

    private static String readJsonString(String json, int start) {
        StringBuilder result = new StringBuilder();
        boolean escaped = false;
        for (int index = start; index < json.length(); index++) {
            char character = json.charAt(index);
            if (!escaped) {
                if (character == '"') {
                    return result.toString();
                }
                if (character == '\\') {
                    escaped = true;
                } else {
                    result.append(character);
                }
                continue;
            }

            escaped = false;
            switch (character) {
                case '"', '\\', '/' -> result.append(character);
                case 'b' -> result.append('\b');
                case 'f' -> result.append('\f');
                case 'n' -> result.append('\n');
                case 'r' -> result.append('\r');
                case 't' -> result.append('\t');
                case 'u' -> {
                    if (index + 4 >= json.length()) {
                        throw new IllegalStateException("Gemini response contains an invalid unicode escape");
                    }
                    String hex = json.substring(index + 1, index + 5);
                    try {
                        result.append((char) Integer.parseInt(hex, 16));
                    } catch (NumberFormatException exception) {
                        throw new IllegalStateException(
                                "Gemini response contains an invalid unicode escape",
                                exception
                        );
                    }
                    index += 4;
                }
                default -> throw new IllegalStateException("Gemini response contains an invalid JSON escape");
            }
        }
        throw new IllegalStateException("Gemini response text is not terminated");
    }

    private static String requireText(String value, String name) {
        String checkedValue = Objects.requireNonNull(value, name + " must not be null").strip();
        if (checkedValue.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return checkedValue;
    }
}
