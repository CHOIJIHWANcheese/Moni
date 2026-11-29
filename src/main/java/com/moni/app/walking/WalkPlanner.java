package com.moni.app.walking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Pure planning logic for selecting a bounded horizontal or occasional vertical walk. */
public final class WalkPlanner {
    public static final int MIN_DISTANCE_PX = 80;
    public static final int MAX_DISTANCE_PX = 240;
    public static final int VERTICAL_CHANCE_PERCENT = 20;

    private WalkPlanner() {
    }

    public static Optional<WalkPlan> createPlan(
            double currentX,
            double currentY,
            double stageWidth,
            double stageHeight,
            double visualMinX,
            double visualMinY,
            double visualMaxX,
            double visualMaxY,
            RandomIntSource random
    ) {
        if (stageWidth <= 0
                || stageHeight <= 0
                || visualMaxX - visualMinX < stageWidth
                || visualMaxY - visualMinY < stageHeight) {
            return Optional.empty();
        }

        double maxStageX = visualMaxX - stageWidth;
        double maxStageY = visualMaxY - stageHeight;
        double startX = clamp(currentX, visualMinX, maxStageX);
        double startY = clamp(currentY, visualMinY, maxStageY);
        double leftSpace = startX - visualMinX;
        double rightSpace = maxStageX - startX;
        double upSpace = startY - visualMinY;
        double downSpace = maxStageY - startY;

        List<WalkDirection> horizontalDirections = new ArrayList<>();
        List<WalkDirection> verticalDirections = new ArrayList<>();
        if (leftSpace >= MIN_DISTANCE_PX) {
            horizontalDirections.add(WalkDirection.LEFT);
        }
        if (rightSpace >= MIN_DISTANCE_PX) {
            horizontalDirections.add(WalkDirection.RIGHT);
        }
        if (upSpace >= MIN_DISTANCE_PX) {
            verticalDirections.add(WalkDirection.UP);
        }
        if (downSpace >= MIN_DISTANCE_PX) {
            verticalDirections.add(WalkDirection.DOWN);
        }

        if (horizontalDirections.isEmpty() && verticalDirections.isEmpty()) {
            return Optional.empty();
        }

        List<WalkDirection> availableDirections = chooseDirectionGroup(
                horizontalDirections,
                verticalDirections,
                random
        );
        WalkDirection direction = availableDirections.get(random.nextInt(availableDirections.size()));
        int requestedDistance = MIN_DISTANCE_PX
                + random.nextInt(MAX_DISTANCE_PX - MIN_DISTANCE_PX + 1);
        double availableDistance = switch (direction) {
            case LEFT -> leftSpace;
            case RIGHT -> rightSpace;
            case UP -> upSpace;
            case DOWN -> downSpace;
        };
        double distance = Math.min(requestedDistance, availableDistance);
        double targetX = startX + direction.horizontalSign() * distance;
        double targetY = startY + direction.verticalSign() * distance;
        return Optional.of(new WalkPlan(direction, startX, startY, targetX, targetY));
    }

    private static List<WalkDirection> chooseDirectionGroup(
            List<WalkDirection> horizontalDirections,
            List<WalkDirection> verticalDirections,
            RandomIntSource random
    ) {
        if (horizontalDirections.isEmpty()) {
            return verticalDirections;
        }
        if (verticalDirections.isEmpty()) {
            return horizontalDirections;
        }
        return random.nextInt(100) < VERTICAL_CHANCE_PERCENT
                ? verticalDirections
                : horizontalDirections;
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(value, maximum));
    }
}
