package com.moni.app.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

class StickyNotesLauncherTest {
    @Test
    void launchUsesTheWindowsStickyNotesAppIdentifier() {
        AtomicReference<String> openedTarget = new AtomicReference<>();
        StickyNotesLauncher launcher = new StickyNotesLauncher(target -> {
            openedTarget.set(target);
            return true;
        });

        assertTrue(launcher.launch());
        assertEquals(StickyNotesLauncher.STICKY_NOTES_APP, openedTarget.get());
    }

    @Test
    void launchReportsWhenWindowsCannotOpenStickyNotes() {
        StickyNotesLauncher launcher = new StickyNotesLauncher(target -> false);

        assertFalse(launcher.launch());
    }

    @Test
    void openStoreUsesTheMicrosoftStickyNotesProductPage() {
        AtomicReference<String> openedTarget = new AtomicReference<>();
        StickyNotesLauncher launcher = new StickyNotesLauncher(target -> {
            openedTarget.set(target);
            return true;
        });

        assertTrue(launcher.openStore());
        assertEquals(StickyNotesLauncher.STICKY_NOTES_STORE, openedTarget.get());
    }
}
