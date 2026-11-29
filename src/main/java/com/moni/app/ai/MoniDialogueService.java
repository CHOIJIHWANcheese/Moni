package com.moni.app.ai;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import com.moni.app.persona.MoniPersona;

/** Generates all character dialogue through AI, with persona-aware local fallback. */
public final class MoniDialogueService {
    static final long RESPONSE_TIMEOUT_SECONDS = 5;

    private final Supplier<Optional<String>> apiKeyLoader;
    private final AiDialogueProvider provider;

    public MoniDialogueService(GeminiApiKeyStore apiKeyStore, AiDialogueProvider provider) {
        this(
                Objects.requireNonNull(apiKeyStore, "apiKeyStore must not be null")::load,
                provider
        );
    }

    MoniDialogueService(
            Supplier<Optional<String>> apiKeyLoader,
            AiDialogueProvider provider
    ) {
        this.apiKeyLoader = Objects.requireNonNull(apiKeyLoader, "apiKeyLoader must not be null");
        this.provider = Objects.requireNonNull(provider, "provider must not be null");
    }

    public boolean isChatAvailable() {
        return loadApiKey().isPresent();
    }

    public CompletableFuture<String> generate(
            MoniPersona persona,
            DialogueContext context
    ) {
        MoniPersona checkedPersona = Objects.requireNonNull(persona, "persona must not be null");
        DialogueContext checkedContext = Objects.requireNonNull(context, "context must not be null");
        String fallback = checkedContext.fallbackMessage();

        String apiKey = loadApiKey().orElse(null);
        if (apiKey == null) {
            return CompletableFuture.completedFuture(fallback);
        }

        CompletableFuture<String> generated;
        try {
            generated = provider.generate(
                    apiKey,
                    checkedPersona.systemPrompt(),
                    checkedContext.situation()
            );
        } catch (RuntimeException exception) {
            return CompletableFuture.completedFuture(fallback);
        }
        if (generated == null) {
            return CompletableFuture.completedFuture(fallback);
        }

        return generated
                .completeOnTimeout(fallback, RESPONSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .exceptionally(error -> fallback)
                .thenApply(message -> normalize(message, fallback));
    }

    private Optional<String> loadApiKey() {
        try {
            return apiKeyLoader.get().filter(key -> !key.isBlank());
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    static String normalize(String message, String fallback) {
        String normalized = Objects.requireNonNullElse(message, "")
                .replaceAll("\\s+", " ")
                .strip();
        if (normalized.length() >= 2
                && normalized.startsWith("\"")
                && normalized.endsWith("\"")) {
            normalized = normalized.substring(1, normalized.length() - 1).strip();
        }
        if (normalized.isEmpty()) {
            normalized = Objects.requireNonNull(fallback, "fallback must not be null").strip();
        }

        return normalized;
    }
}
