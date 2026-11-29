package com.moni.app.settings;

import java.util.Objects;
import java.util.Locale;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.moni.app.ai.GeminiApiKeyStore;
import com.moni.app.ai.GeminiClient;
import com.moni.app.asset.MoniAssetLoader;
import com.moni.app.asset.MoniAssetSet;
import com.moni.app.persona.MoniPersona;

import javafx.application.Platform;

/** Connects the settings window, persistent store, and live Moni configuration. */
public final class MoniSettingsController {
    private final MoniSettingsView view;
    private final MoniSettingsStore store;
    private final Consumer<MoniSettings> settingsApplier;
    private final MoniAssetLoader assetLoader;
    private final GeminiApiKeyStore apiKeyStore;
    private final GeminiClient geminiClient;
    private BiConsumer<String, MoniAssetSet> selectedAssetApplier = (directory, assets) -> { };
    private Consumer<MoniPersona> selectedPersonaApplier = persona -> { };

    public MoniSettingsController(
            MoniSettingsStore store,
            Consumer<MoniSettings> settingsApplier,
            MoniAssetLoader assetLoader,
            GeminiApiKeyStore apiKeyStore,
            GeminiClient geminiClient
    ) {
        view = new MoniSettingsView();
        this.store = Objects.requireNonNull(store, "store must not be null");
        this.settingsApplier = Objects.requireNonNull(settingsApplier, "settingsApplier must not be null");
        this.assetLoader = Objects.requireNonNull(assetLoader, "assetLoader must not be null");
        this.apiKeyStore = Objects.requireNonNull(apiKeyStore, "apiKeyStore must not be null");
        this.geminiClient = Objects.requireNonNull(geminiClient, "geminiClient must not be null");
        view.setOnSave(this::save);
        view.setOnReset(this::reset);
        view.setOnSaveApiKey(this::saveApiKey);
        view.setOnTestAiConnection(this::testAiConnection);
        view.setOnDeleteApiKey(this::deleteApiKey);
    }

    public void show(
            String assetDirectory,
            String personaId,
            BiConsumer<String, MoniAssetSet> selectedAssetApplier,
            Consumer<MoniPersona> selectedPersonaApplier
    ) {
        this.selectedAssetApplier = Objects.requireNonNull(
                selectedAssetApplier,
                "selectedAssetApplier must not be null"
        );
        this.selectedPersonaApplier = Objects.requireNonNull(
                selectedPersonaApplier,
                "selectedPersonaApplier must not be null"
        );
        MoniSettings globalSettings = store.load();
        view.show(new MoniSettings(
                globalSettings.characterSizePercent(),
                globalSettings.popupColorHex(),
                Objects.requireNonNull(assetDirectory, "assetDirectory must not be null"),
                Objects.requireNonNull(personaId, "personaId must not be null")
        ));
        view.setAiRegistered(apiKeyStore.isRegistered());
    }

    public void dispose() {
        view.dispose();
    }

    private void save(MoniSettings settings) {
        try {
            MoniAssetSet assets = assetLoader.loadConfigured(settings.assetDirectory());
            store.saveGlobal(settings);
            settingsApplier.accept(settings);
            selectedAssetApplier.accept(settings.assetDirectory(), assets);
            selectedPersonaApplier.accept(MoniPersona.find(settings.personaId()));
            view.setSettings(settings);
            view.showAssetStatus("현재 모니의 에셋과 설정을 저장했습니다.");
        } catch (IllegalArgumentException exception) {
            view.showAssetError(exception.getMessage());
        }
    }

    private void reset() {
        store.resetGlobal();
        MoniSettings defaults = MoniSettings.defaults();
        settingsApplier.accept(defaults);
        selectedAssetApplier.accept("", assetLoader.loadDefault());
        selectedPersonaApplier.accept(MoniPersona.CHEERFUL);
        view.setSettings(defaults);
        view.showAssetStatus("현재 모니의 에셋과 공통 설정을 초기화했습니다.");
    }

    private void saveApiKey(String apiKey) {
        try {
            apiKeyStore.save(apiKey);
            view.clearApiKeyInput();
            view.setAiRegistered(true);
            view.showAiStatus("API 키를 Windows 암호화 저장소에 저장했습니다.");
        } catch (RuntimeException exception) {
            view.showAiError(exception.getMessage());
        }
    }

    private void testAiConnection() {
        String apiKey;
        try {
            apiKey = apiKeyStore.load().orElse(null);
        } catch (RuntimeException exception) {
            view.showAiError(exception.getMessage());
            return;
        }
        if (apiKey == null) {
            view.showAiError("먼저 Gemini API 키를 저장해 주세요.");
            return;
        }

        view.setAiBusy(true);
        view.showAiStatus("Gemini 연결을 확인하는 중입니다...");
        geminiClient.testConnection(apiKey).whenComplete((response, error) -> Platform.runLater(() -> {
            view.setAiBusy(false);
            if (error != null) {
                view.showAiError(connectionErrorMessage(error));
                return;
            }
            view.showAiStatus("연결 성공: " + response);
        }));
    }

    private void deleteApiKey() {
        apiKeyStore.delete();
        view.setAiRegistered(false);
        view.showAiStatus("저장된 Gemini API 키를 삭제했습니다.");
    }

    private static String connectionErrorMessage(Throwable error) {
        Throwable cause = error;
        while ((cause instanceof CompletionException || cause.getCause() != null)
                && cause.getCause() != null
                && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String detail = Objects.requireNonNullElse(cause.getMessage(), "").toLowerCase(Locale.ROOT);
        if (cause instanceof TimeoutException
                || detail.contains("timeout")
                || detail.contains("timed out")) {
            return "Gemini가 15초 안에 응답하지 않았습니다. 인터넷 연결과 API 키 상태를 확인해 주세요.";
        }
        if (detail.contains("401")
                || detail.contains("403")
                || detail.contains("api_key_invalid")
                || detail.contains("unauthenticated")) {
            return "API 키가 올바르지 않거나 Gemini API 사용 권한이 없습니다.";
        }
        if (detail.contains("429") || detail.contains("quota")) {
            return "Gemini API 무료 사용량 또는 요청 한도를 확인해 주세요.";
        }
        return "Gemini에 연결하지 못했습니다. 인터넷 연결과 API 키 상태를 확인해 주세요.";
    }
}
