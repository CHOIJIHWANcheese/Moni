package com.moni.app;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.moni.app.ai.GeminiApiKeyStore;
import com.moni.app.ai.GeminiClient;
import com.moni.app.ai.MoniDialogueService;
import com.moni.app.asset.MoniAssetLoader;
import com.moni.app.asset.MoniAssetSet;
import com.moni.app.persona.MoniPersona;
import com.moni.app.settings.MoniSettings;
import com.moni.app.settings.MoniSettingsController;
import com.moni.app.settings.MoniSettingsStore;
import com.moni.app.ui.MoniWindowTheme;

import javafx.stage.Stage;

/** Creates, removes, and applies shared configuration to all live Moni instances. */
final class MoniInstanceManager {
    private final List<MoniInstance> instances = new ArrayList<>();
    private final MoniSettingsStore settingsStore;
    private final MoniAssetLoader assetLoader;
    private final Duration sleepAfter;
    private final MoniSettingsController settingsController;
    private final MoniDialogueService dialogueService;

    private MoniSettings currentSettings;
    private MoniInstance primaryInstance;

    MoniInstanceManager(
            MoniSettingsStore settingsStore,
            MoniAssetLoader assetLoader,
            Duration sleepAfter
    ) {
        this.settingsStore = Objects.requireNonNull(settingsStore, "settingsStore must not be null");
        this.assetLoader = Objects.requireNonNull(assetLoader, "assetLoader must not be null");
        this.sleepAfter = Objects.requireNonNull(sleepAfter, "sleepAfter must not be null");
        currentSettings = settingsStore.load();
        MoniWindowTheme.setPopupColor(currentSettings.popupColorHex());
        GeminiApiKeyStore apiKeyStore = new GeminiApiKeyStore();
        GeminiClient geminiClient = new GeminiClient();
        dialogueService = new MoniDialogueService(apiKeyStore, geminiClient);
        settingsController = new MoniSettingsController(
                settingsStore,
                this::applySettings,
                assetLoader,
                apiKeyStore,
                geminiClient
        );
    }

    void startPrimary(Stage primaryStage) {
        MoniAssetSet initialAssets = loadInitialAssets();
        MoniInstance primary = createInstance(
                primaryStage,
                initialAssets,
                currentSettings.assetDirectory(),
                MoniPersona.find(currentSettings.personaId())
        );
        primaryInstance = primary;
        instances.add(primary);
        primary.startInBottomRight(true);
    }

    boolean showForegroundReaction(String situation, Duration duration) {
        for (int index = instances.size() - 1; index >= 0; index--) {
            if (instances.get(index).requestForegroundReaction(situation, duration)) {
                return true;
            }
        }
        return false;
    }

    void dispose() {
        settingsController.dispose();
        List.copyOf(instances).forEach(MoniInstance::dispose);
        instances.clear();
        primaryInstance = null;
    }

    static boolean canSendHome(int instanceCount) {
        return instanceCount > 1;
    }

    private MoniInstance createInstance(
            Stage stage,
            MoniAssetSet assets,
            String assetDirectory,
            MoniPersona persona
    ) {
        return new MoniInstance(
                stage,
                assets,
                assetDirectory,
                currentSettings,
                persona,
                dialogueService,
                sleepAfter,
                this::summon,
                this::sendHome,
                this::openSettings,
                this::hideAllForScreenCapture,
                this::restoreAllAfterScreenCapture
        );
    }

    private void summon(MoniInstance caller) {
        MoniInstance summoned = createInstance(
                new Stage(),
                caller.currentAssets(),
                caller.assetDirectory(),
                caller.persona()
        );
        instances.add(summoned);
        summoned.startNear(caller);
    }

    private void sendHome(MoniInstance target) {
        if (!canSendHome(instances.size())) {
            target.showLastMoniWarning();
            return;
        }
        if (instances.remove(target)) {
            target.dispose();
            if (target == primaryInstance) {
                primaryInstance = instances.getFirst();
                settingsStore.savePrimaryAssetDirectory(primaryInstance.assetDirectory());
                settingsStore.savePrimaryPersonaId(primaryInstance.persona().id());
            }
        }
    }

    private void openSettings(MoniInstance target) {
        settingsController.show(
                target.assetDirectory(),
                target.persona().id(),
                (directory, assets) -> {
                    target.replaceAssets(directory, assets);
                    if (target == primaryInstance) {
                        settingsStore.savePrimaryAssetDirectory(directory);
                    }
                },
                persona -> {
                    target.replacePersona(persona);
                    if (target == primaryInstance) {
                        settingsStore.savePrimaryPersonaId(persona.id());
                        currentSettings = new MoniSettings(
                                currentSettings.characterSizePercent(),
                                currentSettings.popupColorHex(),
                                currentSettings.assetDirectory(),
                                persona.id()
                        );
                    }
                }
        );
    }

    private void applySettings(MoniSettings settings) {
        MoniSettings checkedSettings = Objects.requireNonNull(settings, "settings must not be null");
        currentSettings = new MoniSettings(
                checkedSettings.characterSizePercent(),
                checkedSettings.popupColorHex(),
                "",
                currentSettings.personaId()
        );
        MoniWindowTheme.setPopupColor(checkedSettings.popupColorHex());
        instances.forEach(instance -> instance.applySettings(checkedSettings));
    }

    private void hideAllForScreenCapture() {
        instances.forEach(MoniInstance::hideForScreenCapture);
    }

    private void restoreAllAfterScreenCapture() {
        instances.forEach(MoniInstance::restoreAfterScreenCapture);
    }

    private MoniAssetSet loadInitialAssets() {
        try {
            return assetLoader.loadConfigured(currentSettings.assetDirectory());
        } catch (IllegalArgumentException exception) {
            System.err.println("[Moni] 저장된 에셋을 불러오지 못해 기본 에셋을 사용합니다: "
                    + exception.getMessage());
            return assetLoader.loadDefault();
        }
    }
}
