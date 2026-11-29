package com.moni.app.menu;

import javafx.geometry.Rectangle2D;

/** Calculates a screen-safe position for the owner-bound Moni control panel. */
public final class MoniContextMenuPositioner {
    private static final double CHARACTER_OVERLAP = 24;
    private static final double TOP_OVERLAP = 12;
    private static final double TOP_FALLBACK_OFFSET = 24;
    private static final double SCREEN_MARGIN = 4;

    private MoniContextMenuPositioner() {
    }

    public static MenuPosition position(
            double ownerX,
            double ownerY,
            double ownerWidth,
            double menuWidth,
            double menuHeight,
            Rectangle2D visualBounds
    ) {
        double preferredX = ownerX + ownerWidth - CHARACTER_OVERLAP;
        boolean opensToLeft = preferredX + menuWidth > visualBounds.getMaxX() - SCREEN_MARGIN;
        double x = opensToLeft
                ? ownerX - menuWidth + CHARACTER_OVERLAP
                : preferredX;

        double preferredY = ownerY - TOP_OVERLAP;
        if (preferredY < visualBounds.getMinY() + SCREEN_MARGIN) {
            preferredY = ownerY + TOP_FALLBACK_OFFSET;
        }

        return new MenuPosition(
                clamp(x, visualBounds.getMinX() + SCREEN_MARGIN, visualBounds.getMaxX() - menuWidth - SCREEN_MARGIN),
                clamp(preferredY, visualBounds.getMinY() + SCREEN_MARGIN,
                        visualBounds.getMaxY() - menuHeight - SCREEN_MARGIN),
                opensToLeft
        );
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, Math.max(min, max)));
    }

    public record MenuPosition(double x, double y, boolean opensToLeft) {
    }
}
