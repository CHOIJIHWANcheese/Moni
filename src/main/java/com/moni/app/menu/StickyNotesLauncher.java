package com.moni.app.menu;

import java.util.Objects;

import com.sun.jna.platform.win32.Shell32;
import com.sun.jna.platform.win32.WinDef.INT_PTR;
import com.sun.jna.platform.win32.WinUser;

/** Opens Microsoft Sticky Notes and its Microsoft Store page through Windows Shell. */
final class StickyNotesLauncher {
    static final String STICKY_NOTES_APP =
            "shell:AppsFolder\\Microsoft.MicrosoftStickyNotes_8wekyb3d8bbwe!App";
    static final String STICKY_NOTES_STORE =
            "ms-windows-store://pdp/?ProductId=9NBLGGH4QGHW";

    private static final long SHELL_EXECUTE_SUCCESS_THRESHOLD = 32;

    private final ShellOpener shellOpener;

    StickyNotesLauncher() {
        this(StickyNotesLauncher::shellOpen);
    }

    StickyNotesLauncher(ShellOpener shellOpener) {
        this.shellOpener = Objects.requireNonNull(shellOpener, "shellOpener must not be null");
    }

    boolean launch() {
        return shellOpener.open(STICKY_NOTES_APP);
    }

    boolean openStore() {
        return shellOpener.open(STICKY_NOTES_STORE);
    }

    private static boolean shellOpen(String target) {
        INT_PTR result = Shell32.INSTANCE.ShellExecute(
                null,
                "open",
                target,
                null,
                null,
                WinUser.SW_SHOWNORMAL
        );
        return result != null && result.longValue() > SHELL_EXECUTE_SUCCESS_THRESHOLD;
    }

    @FunctionalInterface
    interface ShellOpener {
        boolean open(String target);
    }
}
