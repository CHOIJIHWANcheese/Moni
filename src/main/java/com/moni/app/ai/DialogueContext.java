package com.moni.app.ai;

import java.util.Objects;

/** Situation prompt and safe local fallback for one dialogue request. */
public record DialogueContext(
        DialogueType type,
        String situation,
        String fallbackMessage
) {
    public DialogueContext {
        type = Objects.requireNonNull(type, "type must not be null");
        situation = requireText(situation, "situation");
        fallbackMessage = requireText(fallbackMessage, "fallbackMessage");
    }

    private static String requireText(String value, String name) {
        String checkedValue = Objects.requireNonNull(value, name + " must not be null").strip();
        if (checkedValue.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return checkedValue;
    }
}
