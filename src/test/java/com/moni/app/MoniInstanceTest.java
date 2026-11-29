package com.moni.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MoniInstanceTest {
    @Test
    void windowSizeGrowsWithTheConfiguredCharacterSize() {
        assertEquals(
                new MoniInstance.WindowSize(64, 80),
                MoniInstance.windowSizeFor(50)
        );
        assertEquals(
                new MoniInstance.WindowSize(128, 160),
                MoniInstance.windowSizeFor(100)
        );
        assertEquals(
                new MoniInstance.WindowSize(256, 320),
                MoniInstance.windowSizeFor(200)
        );
    }
}
