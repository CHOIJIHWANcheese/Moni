package com.moni.app.focus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FocusTimerSettingsTest {
    @Test
    void keepsValidFocusSettings() {
        FocusTimerSettings settings = new FocusTimerSettings(25, 5, true, false);

        assertEquals(25, settings.durationMinutes());
        assertEquals(5, settings.reminderIntervalMinutes());
    }

    @Test
    void rejectsZeroDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FocusTimerSettings(0, 1, true, false)
        );
    }

    @Test
    void rejectsReminderLongerThanFocusDuration() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new FocusTimerSettings(10, 11, true, false)
        );
    }
}
