package com.moni.app.interaction;

import java.util.Objects;
import java.util.Random;
import java.time.Duration;
import javafx.animation.PauseTransition;

import com.moni.app.animation.SpriteAnimator;
import com.moni.app.asset.MoniAssetSet;
import com.moni.app.sleep.SleepController;
import com.moni.app.speech.SpeechBubbleController;
import com.moni.app.walking.RandomIntSource;
import com.moni.app.walking.WalkController;
import com.moni.app.walking.WalkDirection;
import com.moni.app.walking.WalkPlan;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

/** Handles primary-button grabbing and dragging of the Moni stage. */
public final class MoniDragController {
    private static final double MOUSE_ANCHOR_X = 64;
    private static final double MOUSE_ANCHOR_Y = 30;

    private final Stage stage;
    private final ImageView imageView;
    private Image idleImage;
    private Image grabImage;
    private Image walkLeftImage;
    private Image walkRightImage;
    private Image walkUpImage;
    private Image walkDownImage;
    private Image sleepImage;
    private Image talkImage;
    private final SpriteAnimator idleAnimator;
    private final SpriteAnimator grabAnimator;
    private final SpriteAnimator walkAnimator;
    private final SpriteAnimator sleepAnimator;
    private final SpriteAnimator talkAnimator;
    private final MoniStateMachine stateMachine = new MoniStateMachine();
    private final WalkController walkController;
    private final SleepController sleepController;
    private final SpeechBubbleController speechBubbleController;
    private final PauseTransition delayedMessageTimer = new PauseTransition();
    private boolean automaticMovementPaused;
    private boolean focusMovementDisabled;
    private boolean hiddenForScreenCapture;
    private boolean hiddenForFocus;
    private boolean focusReminderVisible;
    private Runnable messageFinishedAction = () -> { };

    public MoniDragController(
            Stage stage,
            ImageView imageView,
            Image idleImage,
            Image grabImage,
            Image walkLeftImage,
            Image walkRightImage,
            Image walkUpImage,
            Image walkDownImage,
            Image sleepImage,
            Image talkImage,
            SpriteAnimator idleAnimator,
            SpriteAnimator grabAnimator,
            SpriteAnimator walkAnimator,
            SpriteAnimator sleepAnimator,
            SpriteAnimator talkAnimator,
            SpeechBubbleController speechBubbleController,
            Duration sleepAfter
    ) {
        this.stage = Objects.requireNonNull(stage, "stage must not be null");
        this.imageView = Objects.requireNonNull(imageView, "imageView must not be null");
        this.idleImage = Objects.requireNonNull(idleImage, "idleImage must not be null");
        this.grabImage = Objects.requireNonNull(grabImage, "grabImage must not be null");
        this.walkLeftImage = Objects.requireNonNull(walkLeftImage, "walkLeftImage must not be null");
        this.walkRightImage = Objects.requireNonNull(walkRightImage, "walkRightImage must not be null");
        this.walkUpImage = Objects.requireNonNull(walkUpImage, "walkUpImage must not be null");
        this.walkDownImage = Objects.requireNonNull(walkDownImage, "walkDownImage must not be null");
        this.sleepImage = Objects.requireNonNull(sleepImage, "sleepImage must not be null");
        this.talkImage = Objects.requireNonNull(talkImage, "talkImage must not be null");
        this.idleAnimator = Objects.requireNonNull(idleAnimator, "idleAnimator must not be null");
        this.grabAnimator = Objects.requireNonNull(grabAnimator, "grabAnimator must not be null");
        this.walkAnimator = Objects.requireNonNull(walkAnimator, "walkAnimator must not be null");
        this.sleepAnimator = Objects.requireNonNull(sleepAnimator, "sleepAnimator must not be null");
        this.talkAnimator = Objects.requireNonNull(talkAnimator, "talkAnimator must not be null");
        RandomIntSource random = new Random()::nextInt;
        walkController = new WalkController(stage, random, this::beginWalking, this::finishWalking);
        sleepController = new SleepController(Objects.requireNonNull(sleepAfter, "sleepAfter must not be null"), this::beginSleeping);
        this.speechBubbleController = Objects.requireNonNull(speechBubbleController, "speechBubbleController must not be null");
        this.speechBubbleController.setOnMessageFinished(this::finishTalking);
    }

    public void start() {
        showIdle();
        walkController.scheduleNextWalk();
        sleepController.start();
    }

    public void install(Scene scene) {
        imageView.addEventHandler(MouseEvent.MOUSE_PRESSED, this::handleMousePressed);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::handleMouseDragged);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, this::handleMouseReleased);
    }

    public void stop() {
        delayedMessageTimer.stop();
        walkController.stop();
        sleepController.stop();
        speechBubbleController.dispose();
        stopAllAnimations();
        stateMachine.resetToIdle();
    }

    /** Stops automatic walking while an overlay UI is open. */
    public void pauseAutomaticMovement() {
        if (automaticMovementPaused) {
            return;
        }

        automaticMovementPaused = true;
        walkController.stop();
        if (stateMachine.finishWalkingToIdle()) {
            showIdle();
        }
    }

    /** Schedules automatic walking again after an overlay UI is closed. */
    public void resumeAutomaticMovement() {
        if (!automaticMovementPaused) {
            return;
        }

        automaticMovementPaused = false;
        scheduleNextWalkIfAllowed();
    }

    public void hideForScreenCapture() {
        hiddenForScreenCapture = true;
        updateVisibility();
    }

    public void restoreAfterScreenCapture() {
        hiddenForScreenCapture = false;
        updateVisibility();
    }

    public void setFocusVisible(boolean visible) {
        hiddenForFocus = !visible;
        updateVisibility();
    }

    public void setFocusMovementEnabled(boolean enabled) {
        focusMovementDisabled = !enabled;
        if (focusMovementDisabled) {
            walkController.stop();
            if (stateMachine.finishWalkingToIdle()) {
                showIdle();
            }
        } else {
            scheduleNextWalkIfAllowed();
        }
    }

    public void restoreAfterFocusSession() {
        hiddenForFocus = false;
        focusReminderVisible = false;
        focusMovementDisabled = false;
        updateVisibility();
        scheduleNextWalkIfAllowed();
    }

    public void replaceAssets(MoniAssetSet assets) {
        MoniAssetSet checkedAssets = Objects.requireNonNull(assets, "assets must not be null");
        delayedMessageTimer.stop();
        speechBubbleController.hide();
        walkController.stop();
        sleepController.stop();
        stopAllAnimations();

        idleImage = checkedAssets.idle();
        grabImage = checkedAssets.grab();
        walkLeftImage = checkedAssets.walkLeft();
        walkRightImage = checkedAssets.walkRight();
        walkUpImage = checkedAssets.walkUp();
        walkDownImage = checkedAssets.walkDown();
        sleepImage = checkedAssets.sleep();
        talkImage = checkedAssets.talk();

        stateMachine.resetToIdle();
        showIdle();
        sleepController.start();
        scheduleNextWalkIfAllowed();
    }

    static StagePosition calculateStagePosition(
            double mouseScreenX,
            double mouseScreenY,
            double mouseAnchorX,
            double mouseAnchorY
    ) {
        return new StagePosition(mouseScreenX - mouseAnchorX, mouseScreenY - mouseAnchorY);
    }

    public void showMessageAfter(String text, Duration displayDuration, Duration delay) {
        delayedMessageTimer.stop();
        delayedMessageTimer.setOnFinished(event -> showMessage(text, displayDuration));
        delayedMessageTimer.setDuration(javafx.util.Duration.millis(delay.toMillis()));
        delayedMessageTimer.playFromStart();
    }

    /**
     * Displays a foreground-program reaction when it will not interrupt a grab or active dialogue.
     * This method must be called from the JavaFX application thread.
     */
    public boolean showForegroundReaction(String text, Duration displayDuration) {
        if (!stateMachine.canShowForegroundReaction()) {
            return false;
        }
        return showMessage(text, displayDuration);
    }

    public boolean canShowForegroundReaction() {
        return stateMachine.canShowForegroundReaction();
    }

    public boolean showFocusReminder(String text, Duration displayDuration) {
        focusReminderVisible = true;
        updateVisibility();
        if (showMessage(text, displayDuration)) {
            return true;
        }
        focusReminderVisible = false;
        updateVisibility();
        return false;
    }

    public boolean showSystemMessage(String text, Duration displayDuration) {
        return showMessage(text, displayDuration);
    }

    public boolean showFarewellMessage(String text, Duration displayDuration, Runnable onFinished) {
        messageFinishedAction = Objects.requireNonNull(onFinished, "onFinished must not be null");
        if (showMessage(text, displayDuration)) {
            return true;
        }

        messageFinishedAction = () -> { };
        return false;
    }

    private void handleMousePressed(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || !stateMachine.beginGrabbing()) {
            return;
        }

        sleepController.recordPrimaryInteraction();
        delayedMessageTimer.stop();
        speechBubbleController.hide();
        walkController.stop();
        stopAllAnimations();
        imageView.setImage(grabImage);
        grabAnimator.start();
        moveStage(event);
        event.consume();
    }

    private void handleMouseDragged(MouseEvent event) {
        if (stateMachine.state() != MoniStateMachine.State.GRABBING) {
            return;
        }

        moveStage(event);
        event.consume();
    }

    private void handleMouseReleased(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY || !stateMachine.releaseGrabToIdle()) {
            return;
        }

        showIdle();
        scheduleNextWalkIfAllowed();
        sleepController.restartAfterInteraction();
        event.consume();
    }

    private void moveStage(MouseEvent event) {
        double characterScale = imageView.getFitWidth() > 0
                ? imageView.getFitWidth() / (MOUSE_ANCHOR_X * 2)
                : 1;
        StagePosition position = calculateStagePosition(
                event.getScreenX(),
                event.getScreenY(),
                MOUSE_ANCHOR_X * characterScale,
                MOUSE_ANCHOR_Y * characterScale
        );
        stage.setX(position.x());
        stage.setY(position.y());
    }

    private boolean beginWalking(WalkPlan plan) {
        if (automaticMovementPaused || focusMovementDisabled) {
            return false;
        }
        if (!stateMachine.beginWalking(plan.direction())) {
            return false;
        }
        stopAllAnimations();
        imageView.setImage(switch (plan.direction()) {
            case LEFT -> walkLeftImage;
            case RIGHT -> walkRightImage;
            case UP -> walkUpImage;
            case DOWN -> walkDownImage;
        });
        walkAnimator.start();
        return true;
    }

    private void finishWalking() {
        if (stateMachine.finishWalkingToIdle()) {
            showIdle();
        }
    }

    private void beginSleeping() {
        if (!stateMachine.beginSleeping()) {
            return;
        }
        walkController.stop();
        stopAllAnimations();
        imageView.setImage(sleepImage);
        sleepAnimator.start();
    }

    private boolean showMessage(String text, Duration displayDuration) {
        if (!stateMachine.beginTalking()) {
            return false;
        }
        walkController.stop();
        sleepController.stop();
        stopAllAnimations();
        imageView.setImage(talkImage);
        talkAnimator.start();
        speechBubbleController.showMessage(text, displayDuration);
        return true;
    }

    private void finishTalking() {
        Runnable finishedAction = messageFinishedAction;
        messageFinishedAction = () -> { };
        focusReminderVisible = false;
        updateVisibility();
        if (stateMachine.finishTalkingToIdle()) {
            showIdle();
            scheduleNextWalkIfAllowed();
            sleepController.restartAfterInteraction();
        }
        finishedAction.run();
    }

    private void scheduleNextWalkIfAllowed() {
        if (!automaticMovementPaused
                && !focusMovementDisabled
                && stateMachine.state() == MoniStateMachine.State.IDLE) {
            walkController.scheduleNextWalk();
        }
    }

    private void updateVisibility() {
        boolean hidden = hiddenForScreenCapture || (hiddenForFocus && !focusReminderVisible);
        stage.setOpacity(hidden ? 0 : 1);
        speechBubbleController.setTemporarilyHidden(hidden);
    }

    private void showIdle() {
        stopAllAnimations();
        imageView.setImage(idleImage);
        idleAnimator.start();
    }

    private void stopAllAnimations() {
        idleAnimator.stop();
        grabAnimator.stop();
        walkAnimator.stop();
        sleepAnimator.stop();
        talkAnimator.stop();
    }

    record StagePosition(double x, double y) {
    }
}
