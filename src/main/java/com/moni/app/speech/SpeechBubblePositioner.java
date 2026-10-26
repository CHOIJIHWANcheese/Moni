package com.moni.app.speech;

import javafx.geometry.Rectangle2D;

/** Pure screen-bounded placement rules for the speech bubble popup. */
public final class SpeechBubblePositioner {
    // Tail-tip coordinates within the 220x110 popup, after the bubble artwork is scaled.
    private static final int TAIL_TIP_X = 187;
    private static final int TAIL_TIP_Y = 83;

    private SpeechBubblePositioner() {
    }

    public static SpeechBubblePosition position(
            double stageX,
            double stageY,
            double stageWidth,
            double stageHeight,
            int bubbleWidth,
            int bubbleHeight,
            Rectangle2D visualBounds
    ) {
        int minX = rounded(visualBounds.getMinX());
        int minY = rounded(visualBounds.getMinY());
        int maxX = rounded(visualBounds.getMaxX());
        int maxY = rounded(visualBounds.getMaxY());
        int characterX = rounded(stageX);
        int characterY = rounded(stageY);
        int characterHeight = rounded(stageHeight);
        int upperLeftX = characterX - TAIL_TIP_X;
        int aboveY = characterY - TAIL_TIP_Y;

        if (aboveY >= minY) {
            return new SpeechBubblePosition(
                    clamp(upperLeftX, minX, maxX - bubbleWidth),
                    clamp(aboveY, minY, maxY - bubbleHeight),
                    SpeechBubblePosition.Placement.ABOVE);
        }

        int belowY = characterY + characterHeight;
        return new SpeechBubblePosition(
                clamp(upperLeftX, minX, maxX - bubbleWidth),
                clamp(belowY, minY, maxY - bubbleHeight),
                SpeechBubblePosition.Placement.BELOW
        );
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private static int rounded(double value) {
        return (int) Math.round(value);
    }
}
