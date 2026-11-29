package com.moni.app.ai;

import java.util.concurrent.CompletableFuture;

/** Provider boundary for generating one short Moni dialogue line. */
public interface AiDialogueProvider {
    CompletableFuture<String> generate(
            String apiKey,
            String systemPrompt,
            String situationPrompt
    );
}
