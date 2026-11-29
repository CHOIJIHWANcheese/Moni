package com.moni.app.focus;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Runs focus sessions and connects their settings to Moni's visibility and movement. */
public final class FocusTimerController {
    private final FocusTimerView view;
    private final Consumer<Boolean> visibilitySetter;
    private final Consumer<Boolean> movementSetter;
    private final IntConsumer reminderPresenter;
    private final Runnable stateRestorer;
    private final Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));

    private FocusTimerSession session;

    public FocusTimerController(
            Stage owner,
            Consumer<Boolean> visibilitySetter,
            Consumer<Boolean> movementSetter,
            IntConsumer reminderPresenter,
            Runnable stateRestorer
    ) {
        view = new FocusTimerView(owner);
        this.visibilitySetter = Objects.requireNonNull(visibilitySetter, "visibilitySetter must not be null");
        this.movementSetter = Objects.requireNonNull(movementSetter, "movementSetter must not be null");
        this.reminderPresenter = Objects.requireNonNull(reminderPresenter, "reminderPresenter must not be null");
        this.stateRestorer = Objects.requireNonNull(stateRestorer, "stateRestorer must not be null");
        timer.setCycleCount(Timeline.INDEFINITE);
        view.setOnStart(this::start);
        view.setOnStop(this::stop);
    }

    public void show() {
        if (session == null) {
            view.showSettings();
        } else {
            view.showRunning(session.remainingSeconds());
        }
    }

    public void dispose() {
        timer.stop();
        if (session != null) {
            session = null;
            stateRestorer.run();
        }
        view.dispose();
    }

    private void start(FocusTimerSettings settings) {
        session = new FocusTimerSession(settings);
        visibilitySetter.accept(settings.showMoni());
        movementSetter.accept(settings.movementEnabled());
        view.showRunning(session.remainingSeconds());
        timer.playFromStart();
    }

    private void tick() {
        if (session == null) {
            return;
        }
        FocusTimerSession.Tick tick = session.tick();
        view.updateRemaining(tick.remainingSeconds());
        if (tick.reminderDue()) {
            reminderPresenter.accept(tick.elapsedMinutes());
        }
        if (tick.completed()) {
            timer.stop();
            session = null;
            stateRestorer.run();
            view.showCompleted();
        }
    }

    private void stop() {
        timer.stop();
        if (session != null) {
            session = null;
            stateRestorer.run();
        }
        view.hide();
    }
}
