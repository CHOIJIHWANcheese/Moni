package com.moni.app.walking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class WalkPlannerTest {
    private static final RandomIntSource LOWEST_VALUE = bound -> 0;

    @Test
    void leftBoundaryCanPlanAHorizontalWalkToTheRight() {
        WalkPlan plan = createPlan(0, 0, sequence(99, 0, 0));

        assertEquals(WalkDirection.RIGHT, plan.direction());
        assertTrue(plan.targetX() >= 0);
        assertTrue(plan.targetX() <= 872);
    }

    @Test
    void rightBoundaryCanPlanAHorizontalWalkToTheLeft() {
        WalkPlan plan = createPlan(872, 0, sequence(99, 0, 0));

        assertEquals(WalkDirection.LEFT, plan.direction());
        assertTrue(plan.targetX() >= 0);
        assertTrue(plan.targetX() <= 872);
    }

    @Test
    void choosesOnlyHorizontalDirectionWhenVerticalSpaceIsUnavailable() {
        WalkPlan plan = WalkPlanner.createPlan(
                40, 0, 128, 160, 0, 0, 1000, 160, LOWEST_VALUE
        ).orElseThrow();

        assertEquals(WalkDirection.RIGHT, plan.direction());
    }

    @Test
    void verticalRollBelowTwentyPercentChoosesVerticalMovement() {
        WalkPlan plan = createPlan(400, 300, sequence(19, 0, 0));

        assertEquals(WalkDirection.UP, plan.direction());
        assertEquals(plan.startX(), plan.targetX());
        assertTrue(plan.targetY() < plan.startY());
    }

    @Test
    void verticalRollAtTwentyPercentChoosesHorizontalMovement() {
        WalkPlan plan = createPlan(400, 300, sequence(20, 0, 0));

        assertEquals(WalkDirection.LEFT, plan.direction());
        assertEquals(plan.startY(), plan.targetY());
        assertTrue(plan.targetX() < plan.startX());
    }

    private static WalkPlan createPlan(double x, double y, RandomIntSource random) {
        return WalkPlanner.createPlan(
                x, y, 128, 160, 0, 0, 1000, 800, random
        ).orElseThrow();
    }

    private static RandomIntSource sequence(int... values) {
        AtomicInteger index = new AtomicInteger();
        return bound -> values[index.getAndIncrement()] % bound;
    }
}
