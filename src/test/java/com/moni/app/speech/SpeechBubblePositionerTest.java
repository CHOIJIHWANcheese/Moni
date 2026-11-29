package com.moni.app.speech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.geometry.Rectangle2D;
import org.junit.jupiter.api.Test;

class SpeechBubblePositionerTest {
    private static final Rectangle2D BOUNDS = new Rectangle2D(0, 0, 1000, 800);

    @Test
    void attachesTheTailToTheCharacterTopLeft() {
        SpeechBubblePosition position = SpeechBubblePositioner.position(872, 300, 128, 160, 220, 110, BOUNDS);

        assertEquals(SpeechBubblePosition.Placement.ABOVE, position.placement());
        assertEquals(685, position.x());
        assertEquals(217, position.y());
    }

    @Test
    void keepsTheUpperLeftPlacementWithinTheLeftScreenEdge() {
        SpeechBubblePosition position = SpeechBubblePositioner.position(0, 300, 128, 160, 220, 110, BOUNDS);

        assertEquals(SpeechBubblePosition.Placement.ABOVE, position.placement());
        assertEquals(0, position.x());
        assertEquals(217, position.y());
    }

    @Test
    void usesBelowPlacementWhenThereIsNoRoomAbove() {
        SpeechBubblePosition position = SpeechBubblePositioner.position(400, 0, 128, 160, 220, 110, BOUNDS);

        assertEquals(SpeechBubblePosition.Placement.BELOW, position.placement());
        assertEquals(160, position.y());
    }

    @Test
    void alwaysKeepsTheBubbleInsideVisualBounds() {
        SpeechBubblePosition position = SpeechBubblePositioner.position(990, 790, 128, 160, 220, 110, BOUNDS);

        assertTrue(position.x() >= BOUNDS.getMinX());
        assertTrue(position.y() >= BOUNDS.getMinY());
        assertTrue(position.x() + 220 <= BOUNDS.getMaxX());
        assertTrue(position.y() + 110 <= BOUNDS.getMaxY());
    }

    @Test
    void movesTheTailDownWhenOnlyTheMiddleSectionGetsTaller() {
        SpeechBubblePosition position = SpeechBubblePositioner.position(
                400, 300, 128, 160, 220, 170, BOUNDS
        );

        assertEquals(SpeechBubblePosition.Placement.ABOVE, position.placement());
        assertEquals(157, position.y());
    }
}
