package com.moni.app.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MoniSettingsStoreTest {
    private final Preferences preferences = Preferences.userRoot().node(
            "/com/moni/tests/settings/" + UUID.randomUUID()
    );

    @AfterEach
    void removeTestPreferences() throws BackingStoreException {
        preferences.removeNode();
        preferences.flush();
    }

    @Test
    void primaryPersonaIsPersisted() {
        MoniSettingsStore store = new MoniSettingsStore(preferences);

        store.savePrimaryPersonaId("calm");

        assertEquals("calm", store.load().personaId());
    }

    @Test
    void unknownStoredPersonaFallsBackToTheDefault() {
        preferences.put("personaId", "missing");
        MoniSettingsStore store = new MoniSettingsStore(preferences);

        assertEquals("cheerful", store.load().personaId());
    }
}
