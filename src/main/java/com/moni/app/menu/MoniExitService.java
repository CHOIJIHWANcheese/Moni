package com.moni.app.menu;

import java.util.Objects;
import java.util.function.Consumer;

import javafx.application.Platform;

/** Requests a graceful shutdown of the entire Moni application. */
final class MoniExitService {
    private final Runnable exitCommand;

    MoniExitService() {
        this(Platform::exit);
    }

    MoniExitService(Runnable exitCommand) {
        this.exitCommand = Objects.requireNonNull(
                exitCommand,
                "exitCommand must not be null"
        );
    }

    void exitAfter(Consumer<Runnable> farewellCommand) {
        Objects.requireNonNull(
                farewellCommand,
                "farewellCommand must not be null"
        ).accept(exitCommand);
    }
}
