package com.moni.app.foreground;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

class ForegroundReactionControllerTest {

    @Test
    void suppressesReactionsDuringTheFirstSixSeconds() {
        Fixture fixture = new Fixture();

        fixture.advance(ForegroundReactionController.STARTUP_SUPPRESSION_MILLIS - 1);
        assertFalse(fixture.request("chrome.exe"));
        fixture.advance(1);
        assertTrue(fixture.request("chrome.exe"));
    }

    @Test
    void preventsRepeatedReactionForTheSameApplicationForSixtySeconds() {
        Fixture fixture = new Fixture();
        fixture.advanceToReactionWindow();

        assertTrue(fixture.request("chrome.exe"));
        fixture.advance(59_999);
        assertFalse(fixture.request("CHROME.EXE"));
        fixture.advance(1);
        assertTrue(fixture.request("chrome.exe"));
    }

    @Test
    void requiresFiveSecondsBetweenDifferentApplications() {
        Fixture fixture = new Fixture();
        fixture.advanceToReactionWindow();

        assertTrue(fixture.request("chrome.exe"));
        fixture.advance(4_999);
        assertFalse(fixture.request("Code.exe"));
        fixture.advance(1);
        assertTrue(fixture.request("Code.exe"));
    }

    @Test
    void rejectsRequestsWhenTheFeatureIsDisabled() {
        Fixture fixture = new Fixture();
        fixture.advanceToReactionWindow();
        fixture.controller.setEnabled(false);

        assertFalse(fixture.request("chrome.exe"));
    }

    @Test
    void doesNotStartCooldownWhenThePresenterRejectsTheMessage() {
        Fixture fixture = new Fixture();
        fixture.advanceToReactionWindow();

        assertFalse(fixture.controller.requestReaction("chrome.exe", message -> false));
        assertTrue(fixture.request("chrome.exe"));
    }

    private static final class Fixture {
        private final AtomicLong now = new AtomicLong();
        private final ForegroundReactionController controller = new ForegroundReactionController(
                new ForegroundReactionRules(), now::get
        );

        void advanceToReactionWindow() {
            advance(ForegroundReactionController.STARTUP_SUPPRESSION_MILLIS);
        }

        void advance(long millis) {
            now.addAndGet(millis);
        }

        boolean request(String executableName) {
            return controller.requestReaction(executableName, message -> true);
        }
    }
}
