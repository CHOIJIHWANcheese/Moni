package com.moni.app.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.Locale;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class GeminiApiKeyStoreTest {
    private final Preferences preferences = Preferences.userRoot().node(
            "/com/moni/tests/gemini/" + UUID.randomUUID()
    );

    @AfterEach
    void removeTestPreferences() throws BackingStoreException {
        preferences.removeNode();
        preferences.flush();
    }

    @Test
    void apiKeyIsEncryptedAndCanBeLoadedForTheCurrentWindowsUser() {
        assumeTrue(System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows"));
        GeminiApiKeyStore store = new GeminiApiKeyStore(preferences);

        store.save("test-gemini-key");

        assertTrue(store.isRegistered());
        assertEquals("test-gemini-key", store.load().orElseThrow());
        assertFalse(preferences.get("geminiApiKeyProtected", "").contains("test-gemini-key"));
    }

    @Test
    void deletingTheKeyRemovesTheRegistration() {
        assumeTrue(System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows"));
        GeminiApiKeyStore store = new GeminiApiKeyStore(preferences);
        store.save("test-gemini-key");

        store.delete();

        assertFalse(store.isRegistered());
        assertTrue(store.load().isEmpty());
    }

    @Test
    void blankApiKeyIsRejected() {
        GeminiApiKeyStore store = new GeminiApiKeyStore(preferences);

        assertThrows(IllegalArgumentException.class, () -> store.save("   "));
    }
}
