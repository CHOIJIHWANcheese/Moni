package com.moni.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoniInstanceManagerTest {
    @Test
    void theLastMoniCannotBeSentHome() {
        assertFalse(MoniInstanceManager.canSendHome(1));
        assertTrue(MoniInstanceManager.canSendHome(2));
    }
}
