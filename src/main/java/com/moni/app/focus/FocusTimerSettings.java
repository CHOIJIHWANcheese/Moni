package com.moni.app.focus;

/** User-selected settings for one focus session. */
public record FocusTimerSettings(
        int durationMinutes,
        int reminderIntervalMinutes,
        boolean showMoni,
        boolean movementEnabled
) {
    public FocusTimerSettings {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("durationMinutes must be positive");
        }
        if (reminderIntervalMinutes <= 0) {
            throw new IllegalArgumentException("reminderIntervalMinutes must be positive");
        }
        if (reminderIntervalMinutes > durationMinutes) {
            throw new IllegalArgumentException("reminderIntervalMinutes must not exceed durationMinutes");
        }
    }
}
