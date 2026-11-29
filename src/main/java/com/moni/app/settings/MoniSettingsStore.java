package com.moni.app.settings;

import java.util.Objects;
import java.util.prefs.Preferences;

import com.moni.app.persona.MoniPersona;

/** Stores non-sensitive Moni preferences in the current Windows user profile. */
public final class MoniSettingsStore {
    private static final String CHARACTER_SIZE_KEY = "characterSizePercent";
    private static final String POPUP_COLOR_KEY = "popupColorHex";
    private static final String ASSET_DIRECTORY_KEY = "assetDirectory";
    private static final String PERSONA_ID_KEY = "personaId";

    private final Preferences preferences;

    public MoniSettingsStore() {
        this(Preferences.userNodeForPackage(MoniSettingsStore.class));
    }

    MoniSettingsStore(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences must not be null");
    }

    public MoniSettings load() {
        int characterSize = preferences.getInt(
                CHARACTER_SIZE_KEY,
                MoniSettings.DEFAULT_SIZE_PERCENT
        );
        if (characterSize < MoniSettings.MIN_SIZE_PERCENT
                || characterSize > MoniSettings.MAX_SIZE_PERCENT) {
            characterSize = MoniSettings.DEFAULT_SIZE_PERCENT;
        }
        String popupColor = preferences.get(
                POPUP_COLOR_KEY,
                MoniSettings.DEFAULT_POPUP_COLOR
        );
        if (popupColor == null || !popupColor.matches("#[0-9a-fA-F]{6}")) {
            popupColor = MoniSettings.DEFAULT_POPUP_COLOR;
        }
        String assetDirectory = preferences.get(ASSET_DIRECTORY_KEY, "");
        String personaId = MoniPersona.find(preferences.get(
                PERSONA_ID_KEY,
                MoniPersona.CHEERFUL.id()
        )).id();
        return new MoniSettings(characterSize, popupColor, assetDirectory, personaId);
    }

    public void saveGlobal(MoniSettings settings) {
        MoniSettings checkedSettings = Objects.requireNonNull(settings, "settings must not be null");
        preferences.putInt(CHARACTER_SIZE_KEY, checkedSettings.characterSizePercent());
        preferences.put(POPUP_COLOR_KEY, checkedSettings.popupColorHex());
    }

    public void savePrimaryAssetDirectory(String assetDirectory) {
        String checkedDirectory = Objects.requireNonNull(
                assetDirectory,
                "assetDirectory must not be null"
        ).strip();
        if (checkedDirectory.isEmpty()) {
            preferences.remove(ASSET_DIRECTORY_KEY);
        } else {
            preferences.put(ASSET_DIRECTORY_KEY, checkedDirectory);
        }
    }

    public void savePrimaryPersonaId(String personaId) {
        preferences.put(PERSONA_ID_KEY, MoniPersona.find(personaId).id());
    }

    public void resetGlobal() {
        preferences.remove(CHARACTER_SIZE_KEY);
        preferences.remove(POPUP_COLOR_KEY);
    }
}
