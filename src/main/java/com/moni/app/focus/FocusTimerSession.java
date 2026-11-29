package com.moni.app.focus;

/** Pure second-by-second focus timer state, independent from JavaFX. */
final class FocusTimerSession {
    private final FocusTimerSettings settings;
    private final int totalSeconds;
    private int elapsedSeconds;

    FocusTimerSession(FocusTimerSettings settings) {
        this.settings = settings;
        totalSeconds = Math.multiplyExact(settings.durationMinutes(), 60);
    }

    Tick tick() {
        if (elapsedSeconds < totalSeconds) {
            elapsedSeconds++;
        }
        boolean reminderDue = elapsedSeconds % (settings.reminderIntervalMinutes() * 60) == 0;
        return new Tick(
                Math.max(totalSeconds - elapsedSeconds, 0),
                elapsedSeconds / 60,
                reminderDue,
                elapsedSeconds >= totalSeconds
        );
    }

    int remainingSeconds() {
        return Math.max(totalSeconds - elapsedSeconds, 0);
    }

    record Tick(int remainingSeconds, int elapsedMinutes, boolean reminderDue, boolean completed) {
    }
}
