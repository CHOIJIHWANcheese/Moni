package com.moni.app.walking;

/** A screen-bounded movement selected for one automatic walk. */
public record WalkPlan(
        WalkDirection direction,
        double startX,
        double startY,
        double targetX,
        double targetY
) {
}
