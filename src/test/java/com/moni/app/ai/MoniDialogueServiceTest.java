package com.moni.app.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import com.moni.app.persona.MoniPersona;

class MoniDialogueServiceTest {
    private static final DialogueContext CONTEXT = new DialogueContext(
            DialogueType.GREETING,
            "첫 인사를 만들어라.",
            "예비 인사"
    );

    @Test
    void missingApiKeyUsesThePersonaFallbackWithoutCallingTheProvider() {
        AtomicBoolean called = new AtomicBoolean();
        AiDialogueProvider provider = (apiKey, systemPrompt, situationPrompt) -> {
            called.set(true);
            return CompletableFuture.completedFuture("AI 인사");
        };
        MoniDialogueService service = new MoniDialogueService(Optional::empty, provider);

        assertEquals("예비 인사", service.generate(MoniPersona.CHEERFUL, CONTEXT).join());
        assertFalse(called.get());
    }

    @Test
    void providerReceivesPersonaAndSituationPrompts() {
        AtomicBoolean receivedPrompts = new AtomicBoolean();
        AiDialogueProvider provider = (apiKey, systemPrompt, situationPrompt) -> {
            receivedPrompts.set(
                    apiKey.equals("key")
                            && systemPrompt.contains(MoniPersona.CALM.personalityPrompt())
                            && situationPrompt.equals(CONTEXT.situation())
            );
            return CompletableFuture.completedFuture("  차분한   AI 인사  ");
        };
        MoniDialogueService service = new MoniDialogueService(
                () -> Optional.of("key"),
                provider
        );

        assertEquals("차분한 AI 인사", service.generate(MoniPersona.CALM, CONTEXT).join());
        assertTrue(receivedPrompts.get());
    }

    @Test
    void failedProviderUsesThePersonaFallback() {
        AiDialogueProvider provider = (apiKey, systemPrompt, situationPrompt) ->
                CompletableFuture.failedFuture(new IllegalStateException("offline"));
        MoniDialogueService service = new MoniDialogueService(
                () -> Optional.of("key"),
                provider
        );

        assertEquals("예비 인사", service.generate(MoniPersona.PLAYFUL, CONTEXT).join());
    }

    @Test
    void generatedDialogueIsNotTruncated() {
        String longMessage = "가".repeat(100);
        AiDialogueProvider provider = (apiKey, systemPrompt, situationPrompt) ->
                CompletableFuture.completedFuture(longMessage);
        MoniDialogueService service = new MoniDialogueService(
                () -> Optional.of("key"),
                provider
        );

        assertEquals(longMessage, service.generate(MoniPersona.COOL, CONTEXT).join());
    }
}
