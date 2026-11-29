package com.moni.app;

import java.time.Duration;

import com.moni.app.asset.MoniAssetLoader;
import com.moni.app.foreground.ForegroundApplicationMonitor;
import com.moni.app.foreground.ForegroundApplicationProviders;
import com.moni.app.foreground.ForegroundReactionController;
import com.moni.app.settings.MoniSettingsStore;
import com.moni.app.sleep.SleepConfiguration;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/** Entry point and application-wide service owner for all Moni instances. */
public final class MoniApplication extends Application {
    private static final Duration FOREGROUND_REACTION_DURATION = Duration.ofSeconds(4);

    private MoniInstanceManager instanceManager;
    private ForegroundApplicationMonitor foregroundMonitor;
    private ForegroundReactionController foregroundReactionController;

    @Override
    public void start(Stage primaryStage) {
        instanceManager = new MoniInstanceManager(
                new MoniSettingsStore(),
                new MoniAssetLoader(),
                SleepConfiguration.fromArguments(getParameters().getRaw())
        );
        instanceManager.startPrimary(primaryStage);

        foregroundReactionController = new ForegroundReactionController();
        foregroundMonitor = new ForegroundApplicationMonitor(
                ForegroundApplicationProviders.forCurrentPlatform(),
                application -> {
                    System.out.println("[Moni] Active app: " + application.executableName());
                    Platform.runLater(() -> foregroundReactionController.requestReaction(
                            application.executableName(),
                            message -> instanceManager.showForegroundReaction(
                                    message,
                                    FOREGROUND_REACTION_DURATION
                            )
                    ));
                }
        );
        foregroundMonitor.start();
    }

    @Override
    public void stop() {
        if (foregroundReactionController != null) {
            foregroundReactionController.setEnabled(false);
        }
        if (foregroundMonitor != null) {
            foregroundMonitor.close();
        }
        if (instanceManager != null) {
            instanceManager.dispose();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
