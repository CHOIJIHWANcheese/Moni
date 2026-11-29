package com.moni.app.ai;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;
import java.util.prefs.Preferences;

import com.sun.jna.platform.win32.Crypt32Util;

/** Stores the user's Gemini API key encrypted for the current Windows account. */
public final class GeminiApiKeyStore {
    private static final String API_KEY = "geminiApiKeyProtected";

    private final Preferences preferences;

    public GeminiApiKeyStore() {
        this(Preferences.userNodeForPackage(GeminiApiKeyStore.class));
    }

    GeminiApiKeyStore(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences must not be null");
    }

    public void save(String apiKey) {
        String checkedKey = Objects.requireNonNull(apiKey, "apiKey must not be null").strip();
        if (checkedKey.isEmpty()) {
            throw new IllegalArgumentException("API 키를 입력해 주세요.");
        }

        byte[] plainText = checkedKey.getBytes(StandardCharsets.UTF_8);
        try {
            byte[] encrypted = Crypt32Util.cryptProtectData(plainText);
            preferences.put(API_KEY, Base64.getEncoder().encodeToString(encrypted));
        } finally {
            Arrays.fill(plainText, (byte) 0);
        }
    }

    public Optional<String> load() {
        String encoded = preferences.get(API_KEY, "");
        if (encoded.isBlank()) {
            return Optional.empty();
        }

        byte[] decrypted = null;
        try {
            byte[] encrypted = Base64.getDecoder().decode(encoded);
            decrypted = Crypt32Util.cryptUnprotectData(encrypted);
            return Optional.of(new String(decrypted, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("저장된 Gemini API 키를 읽지 못했습니다.", exception);
        } finally {
            if (decrypted != null) {
                Arrays.fill(decrypted, (byte) 0);
            }
        }
    }

    public boolean isRegistered() {
        return !preferences.get(API_KEY, "").isBlank();
    }

    public void delete() {
        preferences.remove(API_KEY);
    }
}
