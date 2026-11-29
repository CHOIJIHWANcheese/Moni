package com.moni.app.focus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FocusTimerSessionTest {
    @Test
    void reportsAtTheConfiguredMinuteInterval() {
        FocusTimerSession session = new FocusTimerSession(
                new FocusTimerSettings(10, 5, true, false)
        );

        FocusTimerSession.Tick tick = advance(session, 5 * 60);

        assertTrue(tick.reminderDue());
        assertEquals(5, tick.elapsedMinutes());
        assertEquals(5 * 60, tick.remainingSeconds());
        assertFalse(tick.completed());
    }

    @Test
    void completesAtTheConfiguredDuration() {
        FocusTimerSession session = new FocusTimerSession(
                new FocusTimerSettings(1, 1, false, false)
        );

        FocusTimerSession.Tick tick = advance(session, 60);

        assertTrue(tick.reminderDue());
        assertTrue(tick.completed());
        assertEquals(0, tick.remainingSeconds());
    }

    @Test
    void doesNotReportBeforeTheConfiguredInterval() {
        FocusTimerSession session = new FocusTimerSession(
                new FocusTimerSettings(10, 5, true, true)
        );

        FocusTimerSession.Tick tick = advance(session, 4 * 60 + 59);

        assertFalse(tick.reminderDue());
        assertFalse(tick.completed());
    }

    private static FocusTimerSession.Tick advance(FocusTimerSession session, int seconds) {
        FocusTimerSession.Tick tick = null;
        for (int index = 0; index < seconds; index++) {
            tick = session.tick();
        }
        return tick;
    }
}
