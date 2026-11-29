package com.moni.app.menu;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

class MoniExitServiceTest {
    @Test
    void exitRunsOnlyAfterTheFarewellCompletes() {
        AtomicBoolean exited = new AtomicBoolean();
        AtomicReference<Runnable> farewellCompletion = new AtomicReference<>();
        MoniExitService service = new MoniExitService(
                () -> exited.set(true)
        );

        service.exitAfter(farewellCompletion::set);

        assertFalse(exited.get());
        assertNotNull(farewellCompletion.get());
        farewellCompletion.get().run();
        assertTrue(exited.get());
    }
}
