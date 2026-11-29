package com.moni.app.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MoniSettingsTest {
    @Test
    void defaultsUseTheOriginalCharacterSize() {
        assertEquals(100, MoniSettings.defaults().characterSizePercent());
    }

    @Test
    void characterSizeMustStayWithinTheSupportedRange() {
        assertThrows(IllegalArgumentException.class, () -> new MoniSettings(49, "#BEEAF8", "", "cheerful"));
        assertThrows(IllegalArgumentException.class, () -> new MoniSettings(201, "#BEEAF8", "", "cheerful"));
    }

    @Test
    void boundaryCharacterSizesAreAccepted() {
        assertEquals(50, new MoniSettings(50, "#BEEAF8", "", "cheerful").characterSizePercent());
        assertEquals(200, new MoniSettings(200, "#BEEAF8", "", "cheerful").characterSizePercent());
    }

    @Test
    void popupColorUsesUppercaseHexAndRejectsInvalidValues() {
        assertEquals("#A1B2C3", new MoniSettings(100, "#a1b2c3", "", "cheerful").popupColorHex());
        assertThrows(IllegalArgumentException.class, () -> new MoniSettings(100, "blue", "", "cheerful"));
    }

    @Test
    void assetDirectoryIsTrimmed() {
        assertEquals("C:\\MoniAssets", new MoniSettings(
                100,
                "#BEEAF8",
                "  C:\\MoniAssets  ",
                "cheerful"
        ).assetDirectory());
    }

    @Test
    void unknownPersonaFallsBackToTheDefault() {
        assertEquals("cheerful", new MoniSettings(
                100,
                "#BEEAF8",
                "",
                "missing"
        ).personaId());
    }
}
