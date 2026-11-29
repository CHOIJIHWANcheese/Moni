package com.moni.app.menu;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.image.ImageView;
import javafx.scene.input.ContextMenuEvent;
import javafx.stage.Popup;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Coordinates the custom Moni menu popup independently from future feature implementations. */
public final class MoniContextMenuController {
    private final Stage owner;
    private final ImageView trigger;
    private final Runnable onMenuShown;
    private final Runnable onMenuHidden;
    private final Runnable onCaptureHidden;
    private final Runnable onCaptureRestored;
    private final Runnable onFocusTimerRequested;
    private final Runnable onSettingsRequested;
    private final Runnable onSummonRequested;
    private final Runnable onSendHomeRequested;
    private final Runnable onChatRequested;
    private final Consumer<Runnable> onExitConfirmed;
    private final ScreenCaptureService screenCaptureService = new ScreenCaptureService();
    private final StickyNotesLauncher stickyNotesLauncher = new StickyNotesLauncher();
    private final MoniExitService exitService = new MoniExitService();
    private final MoniContextMenuView view = new MoniContextMenuView();
    private final MoniExitConfirmationView exitConfirmationView;
    private final Popup popup = new Popup();
    private final Timeline showAnimation = new Timeline(
            new KeyFrame(Duration.ZERO, event -> view.setOpacity(0)),
            new KeyFrame(Duration.millis(40), event -> view.setOpacity(0.55)),
            new KeyFrame(Duration.millis(120), event -> view.setOpacity(1))
    );
    private final PauseTransition captureLaunchDelay = new PauseTransition(Duration.millis(150));
    private final PauseTransition captureRestoreDelay = new PauseTransition(Duration.seconds(1));

    public MoniContextMenuController(
            Stage owner,
            ImageView trigger,
            Runnable onMenuShown,
            Runnable onMenuHidden,
            Runnable onCaptureHidden,
            Runnable onCaptureRestored,
            Runnable onFocusTimerRequested,
            Runnable onSettingsRequested,
            Runnable onSummonRequested,
            Runnable onSendHomeRequested,
            Runnable onChatRequested,
            Consumer<Runnable> onExitConfirmed
    ) {
        this.owner = Objects.requireNonNull(owner, "owner must not be null");
        this.trigger = Objects.requireNonNull(trigger, "trigger must not be null");
        this.onMenuShown = Objects.requireNonNull(onMenuShown, "onMenuShown must not be null");
        this.onMenuHidden = Objects.requireNonNull(onMenuHidden, "onMenuHidden must not be null");
        this.onCaptureHidden = Objects.requireNonNull(onCaptureHidden, "onCaptureHidden must not be null");
        this.onCaptureRestored = Objects.requireNonNull(onCaptureRestored, "onCaptureRestored must not be null");
        this.onFocusTimerRequested = Objects.requireNonNull(
                onFocusTimerRequested,
                "onFocusTimerRequested must not be null"
        );
        this.onSettingsRequested = Objects.requireNonNull(
                onSettingsRequested,
                "onSettingsRequested must not be null"
        );
        this.onSummonRequested = Objects.requireNonNull(
                onSummonRequested,
                "onSummonRequested must not be null"
        );
        this.onSendHomeRequested = Objects.requireNonNull(
                onSendHomeRequested,
                "onSendHomeRequested must not be null"
        );
        this.onChatRequested = Objects.requireNonNull(onChatRequested, "onChatRequested must not be null");
        this.onExitConfirmed = Objects.requireNonNull(
                onExitConfirmed,
                "onExitConfirmed must not be null"
        );
        exitConfirmationView = new MoniExitConfirmationView(owner);

        captureLaunchDelay.setOnFinished(event -> {
            screenCaptureService.launch();
            captureRestoreDelay.playFromStart();
        });
        captureRestoreDelay.setOnFinished(event -> onCaptureRestored.run());

        popup.setAutoFix(false);
        popup.setAutoHide(true);
        popup.setHideOnEscape(true);
        popup.getContent().add(view);
        popup.setOnHidden(event -> onMenuHidden.run());
        view.setOnAction(this::handleAction);
    }

    public void install() {
        trigger.addEventHandler(ContextMenuEvent.CONTEXT_MENU_REQUESTED, this::handleContextMenuRequest);
    }

    public void dispose() {
        showAnimation.stop();
        trigger.removeEventHandler(ContextMenuEvent.CONTEXT_MENU_REQUESTED, this::handleContextMenuRequest);
        popup.hide();
        exitConfirmationView.dispose();
    }

    private void handleContextMenuRequest(ContextMenuEvent event) {
        if (popup.isShowing()) {
            popup.hide();
        } else {
            show();
        }
        event.consume();
    }

    private void show() {
        MoniContextMenuPositioner.MenuPosition position = MoniContextMenuPositioner.position(
                owner.getX(),
                owner.getY(),
                owner.getWidth(),
                MoniContextMenuView.WIDTH,
                MoniContextMenuView.HEIGHT,
                currentScreen().getVisualBounds()
        );
        onMenuShown.run();
        popup.show(owner, position.x(), position.y());
        showAnimation.playFromStart();
    }

    private void handleAction(MoniMenuAction action) {
        if (action == MoniMenuAction.SCREEN_CAPTURE) {
            popup.hide();
            onCaptureHidden.run();
            captureLaunchDelay.playFromStart();
            return;
        }

        if (action == MoniMenuAction.STICKY_NOTE) {
            popup.hide();
            if (!stickyNotesLauncher.launch()) {
                showStickyNotesInstallGuide();
            }
            return;
        }

        if (action == MoniMenuAction.FOCUS_TIMER) {
            popup.hide();
            onFocusTimerRequested.run();
            return;
        }

        if (action == MoniMenuAction.SETTINGS) {
            popup.hide();
            onSettingsRequested.run();
            return;
        }

        if (action == MoniMenuAction.SUMMON_MONI) {
            popup.hide();
            onSummonRequested.run();
            return;
        }

        if (action == MoniMenuAction.SEND_HOME) {
            popup.hide();
            onSendHomeRequested.run();
            return;
        }

        if (action == MoniMenuAction.CHAT) {
            popup.hide();
            onChatRequested.run();
            return;
        }

        if (action == MoniMenuAction.EXIT) {
            popup.hide();
            exitConfirmationView.show(() -> exitService.exitAfter(onExitConfirmed));
            return;
        }

        System.out.println("[Moni] " + action.displayName() + ": 준비 중");
        popup.hide();
    }

    private void showStickyNotesInstallGuide() {
        ButtonType openStore = new ButtonType("Microsoft Store 열기", ButtonBar.ButtonData.OK_DONE);
        ButtonType close = new ButtonType("닫기", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "", openStore, close);
        alert.initOwner(owner);
        alert.setTitle("스티커 메모 설치 필요");
        alert.setHeaderText("Windows 스티커 메모가 설치되어 있지 않습니다.");
        alert.setContentText("Microsoft Store에서 Microsoft Sticky Notes를 설치한 뒤 다시 시도해 주세요.");
        alert.showAndWait()
                .filter(openStore::equals)
                .ifPresent(ignored -> {
                    if (!stickyNotesLauncher.openStore()) {
                        System.err.println("[Moni] Microsoft Store의 스티커 메모 페이지를 열지 못했습니다.");
                    }
                });
    }

    private Screen currentScreen() {
        List<Screen> screens = Screen.getScreensForRectangle(
                owner.getX(), owner.getY(), Math.max(owner.getWidth(), 1), Math.max(owner.getHeight(), 1)
        );
        return screens.isEmpty() ? Screen.getPrimary() : screens.getFirst();
    }
}
