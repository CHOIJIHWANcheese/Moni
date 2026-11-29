package com.moni.app.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.Test;

class MoniContextMenuPositionerTest {
    private static final Rectangle2D SCREEN = new Rectangle2D(0, 0, 1920, 1080);

    @Test
    void opensToTheRightWithASmallCharacterOverlapWhenThereIsRoom() {
        MoniContextMenuPositioner.MenuPosition position = MoniContextMenuPositioner.position(
                400, 300, 128, 208, 300, SCREEN
        );

        assertEquals(504, position.x());
        assertEquals(288, position.y());
        assertFalse(position.opensToLeft());
    }

    @Test
    void opensToTheLeftAtTheRightScreenEdge() {
        MoniContextMenuPositioner.MenuPosition position = MoniContextMenuPositioner.position(
                1800, 300, 128, 208, 300, SCREEN
        );

        assertEquals(1616, position.x());
        assertTrue(position.opensToLeft());
    }

    @Test
    void movesDownWhenThereIsNoSpaceAboveTheCharacter() {
        MoniContextMenuPositioner.MenuPosition position = MoniContextMenuPositioner.position(
                400, 5, 128, 208, 300, SCREEN
        );

        assertEquals(29, position.y());
    }

    @Test
    void keepsThePanelInsideTheBottomScreenEdge() {
        MoniContextMenuPositioner.MenuPosition position = MoniContextMenuPositioner.position(
                400, 1000, 128, 208, 300, SCREEN
        );

        assertEquals(776, position.y());
    }
}
