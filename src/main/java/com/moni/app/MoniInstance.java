package com.moni.app;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import com.moni.app.ai.DialogueContext;
import com.moni.app.ai.DialogueType;
import com.moni.app.ai.MoniDialogueService;
import com.moni.app.animation.GrabSpriteAnimator;
import com.moni.app.animation.IdleSpriteAnimator;
import com.moni.app.animation.SleepSpriteAnimator;
import com.moni.app.animation.TalkSpriteAnimator;
import com.moni.app.animation.WalkSpriteAnimator;
import com.moni.app.asset.MoniAssetSet;
import com.moni.app.focus.FocusTimerController;
import com.moni.app.interaction.MoniDragController;
import com.moni.app.menu.MoniContextMenuController;
import com.moni.app.persona.MoniPersona;
import com.moni.app.settings.MoniSettings;
import com.moni.app.speech.SpeechBubbleController;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/** Owns one independently moving and interactive Moni window. */
final class MoniInstance {
    private static final double FRAME_WIDTH = 128;
    private static final double FRAME_HEIGHT = 160;
    private static final double SCREEN_MARGIN = 24;
    private static final double SUMMON_GAP = 24;
    private static final Duration CHAT_REPLY_DURATION = Duration.ofSeconds(8);

    private final Stage stage;
    private final ImageView imageView;
    private final MoniDragController dragController;
    private final FocusTimerController focusTimerController;
    private final MoniContextMenuController contextMenuController;
    private final MoniDialogueService dialogueService;
    private final PauseTransition greetingDelay = new PauseTransition();
    private final PauseTransition chatReplyRetry = new PauseTransition(javafx.util.Duration.millis(150));
    private MoniAssetSet currentAssets;
    private String assetDirectory;
    private MoniPersona persona;
    private MoniChatView chatView;
    private boolean disposed;

    MoniInstance(
            Stage stage,
            MoniAssetSet assets,
            String assetDirectory,
            MoniSettings settings,
            MoniPersona persona,
            MoniDialogueService dialogueService,
            Duration sleepAfter,
            Consumer<MoniInstance> summonRequested,
            Consumer<MoniInstance> sendHomeRequested,
            Consumer<MoniInstance> settingsRequested,
            Runnable captureHidden,
            Runnable captureRestored
    ) {
        this.stage = Objects.requireNonNull(stage, "stage must not be null");
        MoniAssetSet checkedAssets = Objects.requireNonNull(assets, "assets must not be null");
        currentAssets = checkedAssets;
        this.assetDirectory = Objects.requireNonNull(
                assetDirectory,
                "assetDirectory must not be null"
        ).strip();
        MoniSettings checkedSettings = Objects.requireNonNull(settings, "settings must not be null");
        this.persona = Objects.requireNonNull(persona, "persona must not be null");
        this.dialogueService = Objects.requireNonNull(
                dialogueService,
                "dialogueService must not be null"
        );
        imageView = new ImageView(checkedAssets.idle());
        imageView.setSmooth(false);
        setImageSize(checkedSettings.characterSizePercent());

        var idleAnimator = new IdleSpriteAnimator(imageView);
        var grabAnimator = new GrabSpriteAnimator(imageView);
        var walkAnimator = new WalkSpriteAnimator(imageView);
        var sleepAnimator = new SleepSpriteAnimator(imageView);
        var talkAnimator = new TalkSpriteAnimator(imageView);
        var speechBubbleController = new SpeechBubbleController(stage);
        double initialScale = checkedSettings.characterSizePercent() / 100.0;
        var scene = new Scene(
                new Group(imageView),
                FRAME_WIDTH * initialScale,
                FRAME_HEIGHT * initialScale,
                Color.TRANSPARENT
        );

        dragController = new MoniDragController(
                stage,
                imageView,
                checkedAssets.idle(),
                checkedAssets.grab(),
                checkedAssets.walkLeft(),
                checkedAssets.walkRight(),
                checkedAssets.walkUp(),
                checkedAssets.walkDown(),
                checkedAssets.sleep(),
                checkedAssets.talk(),
                idleAnimator,
                grabAnimator,
                walkAnimator,
                sleepAnimator,
                talkAnimator,
                speechBubbleController,
                Objects.requireNonNull(sleepAfter, "sleepAfter must not be null")
        );
        dragController.install(scene);
        var fileDropController = new MoniFileDropController(
                stage,
                message -> dragController.showSystemMessage(message, Duration.ofSeconds(5)),
                this::showFileDeleted
        );
        scene.setOnDragOver(fileDropController::acceptFileDrop);
        scene.setOnDragDropped(fileDropController::confirmFileDeletion);
        focusTimerController = new FocusTimerController(
                stage,
                dragController::setFocusVisible,
                dragController::setFocusMovementEnabled,
                this::showFocusReminder,
                dragController::restoreAfterFocusSession
        );
        contextMenuController = new MoniContextMenuController(
                stage,
                imageView,
                dragController::pauseAutomaticMovement,
                dragController::resumeAutomaticMovement,
                Objects.requireNonNull(captureHidden, "captureHidden must not be null"),
                Objects.requireNonNull(captureRestored, "captureRestored must not be null"),
                focusTimerController::show,
                () -> settingsRequested.accept(this),
                () -> summonRequested.accept(this),
                () -> sendHomeRequested.accept(this),
                this::openChat,
                this::showFarewell
        );
        contextMenuController.install();
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.setAlwaysOnTop(true);
    }

    void startInBottomRight(boolean showGreeting) {
        start();
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMaxX() - stage.getWidth() - SCREEN_MARGIN);
        stage.setY(bounds.getMaxY() - stage.getHeight() - SCREEN_MARGIN);
        if (showGreeting) {
            greetingDelay.stop();
            greetingDelay.setDuration(javafx.util.Duration.seconds(1));
            greetingDelay.setOnFinished(event -> requestDialogue(
                    new DialogueContext(
                            DialogueType.GREETING,
                            "사용자가 Moni를 실행했다. 현재 성격에 맞는 자연스러운 첫 인사를 한 문장으로 만들어라.",
                            persona.fallbackGreeting()
                    ),
                    Duration.ofSeconds(4)
            ));
            greetingDelay.playFromStart();
        }
    }

    void startNear(MoniInstance source) {
        Objects.requireNonNull(source, "source must not be null");
        start();
        Rectangle2D bounds = source.currentScreen().getVisualBounds();
        double targetX = source.stage.getX() - stage.getWidth() - SUMMON_GAP;
        if (targetX < bounds.getMinX()) {
            targetX = source.stage.getX() + source.stage.getWidth() + SUMMON_GAP;
        }
        double targetY = source.stage.getY() + SUMMON_GAP;
        stage.setX(clamp(targetX, bounds.getMinX(), bounds.getMaxX() - stage.getWidth()));
        stage.setY(clamp(targetY, bounds.getMinY(), bounds.getMaxY() - stage.getHeight()));
    }

    void applySettings(MoniSettings settings) {
        applyCharacterSize(Objects.requireNonNull(settings, "settings must not be null").characterSizePercent());
    }

    String assetDirectory() {
        return assetDirectory;
    }

    MoniAssetSet currentAssets() {
        return currentAssets;
    }

    MoniPersona persona() {
        return persona;
    }

    void replaceAssets(String assetDirectory, MoniAssetSet assets) {
        this.assetDirectory = Objects.requireNonNull(
                assetDirectory,
                "assetDirectory must not be null"
        ).strip();
        currentAssets = Objects.requireNonNull(assets, "assets must not be null");
        dragController.replaceAssets(assets);
    }

    void replacePersona(MoniPersona persona) {
        this.persona = Objects.requireNonNull(persona, "persona must not be null");
    }

    void hideForScreenCapture() {
        dragController.hideForScreenCapture();
    }

    void restoreAfterScreenCapture() {
        dragController.restoreAfterScreenCapture();
    }

    boolean requestForegroundReaction(String situation, Duration duration) {
        if (!dragController.canShowForegroundReaction()) {
            return false;
        }
        dialogueService.generate(
                persona,
                new DialogueContext(
                        DialogueType.FOREGROUND_APPLICATION,
                        situation + " 현재 성격에 맞는 자연스러운 반응을 한 문장으로 만들어라.",
                        persona.fallbackForegroundReaction()
                )
        ).thenAccept(message -> Platform.runLater(() -> {
            if (!disposed) {
                dragController.showForegroundReaction(message, duration);
            }
        }));
        return true;
    }

    void showLastMoniWarning() {
        requestDialogue(
                new DialogueContext(
                        DialogueType.LAST_MONI_WARNING,
                        "사용자가 마지막 남은 Moni를 집으로 보내려 한다. 마지막 Moni는 남아 있어야 한다고 짧게 알려라.",
                        persona.fallbackLastMoniMessage()
                ),
                Duration.ofSeconds(3)
        );
    }

    void dispose() {
        if (disposed) {
            return;
        }
        disposed = true;
        greetingDelay.stop();
        chatReplyRetry.stop();
        if (chatView != null) {
            chatView.dispose();
        }
        contextMenuController.dispose();
        focusTimerController.dispose();
        dragController.stop();
        stage.close();
    }

    private void start() {
        stage.show();
        dragController.start();
    }

    private void openChat() {
        if (!dialogueService.isChatAvailable()) {
            dragController.showSystemMessage(
                    "설정 → AI에서 Gemini API 키를 등록해 주세요.",
                    Duration.ofSeconds(5)
            );
            return;
        }
        if (chatView == null) {
            chatView = new MoniChatView(stage, this::sendChatMessage, this::showChatReply);
        }
        chatView.show();
    }

    private void showChatReply(String reply) {
        if (!disposed && !dragController.showSystemMessage(reply, CHAT_REPLY_DURATION)) {
            chatReplyRetry.setOnFinished(event -> showChatReply(reply));
            chatReplyRetry.playFromStart();
        }
    }

    private CompletableFuture<String> sendChatMessage(String conversationPrompt) {
        return dialogueService.generate(persona, new DialogueContext(
                DialogueType.CHAT,
                conversationPrompt,
                MoniChatView.RESPONSE_UNAVAILABLE
        ));
    }

    private void showFocusReminder(int elapsedMinutes) {
        dialogueService.generate(
                persona,
                new DialogueContext(
                        DialogueType.FOCUS_REMINDER,
                        elapsedMinutes + "분 동안 집중했다. 현재 성격에 맞게 짧게 칭찬하고 응원해라.",
                        persona.fallbackFocusReminderMessage(elapsedMinutes)
                )
        ).thenAccept(message -> Platform.runLater(() -> {
            if (!disposed) {
                dragController.showFocusReminder(message, Duration.ofSeconds(4));
            }
        }));
    }

    private void showFarewell(Runnable exitCommand) {
        Objects.requireNonNull(exitCommand, "exitCommand must not be null");
        dialogueService.generate(
                persona,
                new DialogueContext(
                        DialogueType.FAREWELL,
                        "사용자가 Moni를 종료하려 한다. 현재 성격에 맞는 짧은 작별 인사를 만들어라.",
                        persona.fallbackFarewell()
                )
        ).thenAccept(message -> Platform.runLater(() -> {
            if (disposed) {
                return;
            }
            boolean farewellStarted = dragController.showFarewellMessage(
                    message,
                    Duration.ofSeconds(2),
                    exitCommand
            );
            if (!farewellStarted) {
                exitCommand.run();
            }
        }));
    }

    private void showFileDeleted() {
        requestDialogue(new DialogueContext(
                DialogueType.FILE_DELETED,
                "사용자가 확인한 파일 한 개가 영구 삭제되었다. 현재 성격에 맞게 완료를 한 문장으로 알려라.",
                persona.fallbackFileDeleted()
        ), Duration.ofSeconds(5));
    }

    private void requestDialogue(DialogueContext context, Duration duration) {
        dialogueService.generate(persona, context).thenAccept(message -> Platform.runLater(() -> {
            if (!disposed) {
                dragController.showSystemMessage(message, duration);
            }
        }));
    }

    private void applyCharacterSize(int sizePercent) {
        boolean showing = stage.isShowing();
        double right = showing ? stage.getX() + stage.getWidth() : 0;
        double bottom = showing ? stage.getY() + stage.getHeight() : 0;
        Rectangle2D screenBounds = showing ? currentScreen().getVisualBounds() : null;
        WindowSize size = windowSizeFor(sizePercent);
        imageView.setFitWidth(size.width());
        imageView.setFitHeight(size.height());
        if (showing) {
            stage.setWidth(size.width());
            stage.setHeight(size.height());
            stage.setX(clamp(
                    right - size.width(),
                    screenBounds.getMinX(),
                    screenBounds.getMaxX() - size.width()
            ));
            stage.setY(clamp(
                    bottom - size.height(),
                    screenBounds.getMinY(),
                    screenBounds.getMaxY() - size.height()
            ));
        }
    }

    private void setImageSize(int sizePercent) {
        WindowSize size = windowSizeFor(sizePercent);
        imageView.setFitWidth(size.width());
        imageView.setFitHeight(size.height());
    }

    static WindowSize windowSizeFor(int sizePercent) {
        double scale = sizePercent / 100.0;
        return new WindowSize(FRAME_WIDTH * scale, FRAME_HEIGHT * scale);
    }

    private Screen currentScreen() {
        List<Screen> screens = Screen.getScreensForRectangle(
                stage.getX(),
                stage.getY(),
                Math.max(stage.getWidth(), 1),
                Math.max(stage.getHeight(), 1)
        );
        return screens.isEmpty() ? Screen.getPrimary() : screens.getFirst();
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(value, maximum));
    }

    record WindowSize(double width, double height) {
    }
}
