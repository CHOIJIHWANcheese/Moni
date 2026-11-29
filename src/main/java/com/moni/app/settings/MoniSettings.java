package com.moni.app.settings;

import java.util.Locale;
import java.util.Objects;

import com.moni.app.persona.MoniPersona;

/** Persisted user-configurable Moni settings. */
public record MoniSettings(
        int characterSizePercent,
        String popupColorHex,
        String assetDirectory,
        String personaId
) {
    public static final int MIN_SIZE_PERCENT = 50;
    public static final int MAX_SIZE_PERCENT = 200;
    public static final int DEFAULT_SIZE_PERCENT = 100;
    public static final String DEFAULT_POPUP_COLOR = "#BEEAF8";

    public MoniSettings {
        if (characterSizePercent < MIN_SIZE_PERCENT
                || characterSizePercent > MAX_SIZE_PERCENT) {
            throw new IllegalArgumentException(
                    "characterSizePercent must be between 50 and 200"
            );
        }
        if (popupColorHex == null || !popupColorHex.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("popupColorHex must use #RRGGBB format");
        }
        popupColorHex = popupColorHex.toUpperCase(Locale.ROOT);
        assetDirectory = Objects.requireNonNull(
                assetDirectory,
                "assetDirectory must not be null"
        ).strip();
        personaId = MoniPersona.find(personaId).id();
    }

    public static MoniSettings defaults() {
        return new MoniSettings(
                DEFAULT_SIZE_PERCENT,
                DEFAULT_POPUP_COLOR,
                "",
                MoniPersona.CHEERFUL.id()
        );
    }
}
