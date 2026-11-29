package com.moni.app.interaction;

import com.moni.app.walking.WalkDirection;

/** Single explicit state model for Moni's idle, grab, and walk behavior. */
final class MoniStateMachine {
    enum State {
        IDLE,
        GRABBING,
        WALKING_LEFT,
        WALKING_RIGHT,
        WALKING_UP,
        WALKING_DOWN,
        SLEEPING,
        TALKING
    }

    private State state = State.IDLE;

    State state() {
        return state;
    }

    boolean beginWalking(WalkDirection direction) {
        if (state != State.IDLE) {
            return false;
        }
        state = switch (direction) {
            case LEFT -> State.WALKING_LEFT;
            case RIGHT -> State.WALKING_RIGHT;
            case UP -> State.WALKING_UP;
            case DOWN -> State.WALKING_DOWN;
        };
        return true;
    }

    boolean beginGrabbing() {
        if (state == State.GRABBING) {
            return false;
        }
        state = State.GRABBING;
        return true;
    }

    boolean beginSleeping() {
        if (state != State.IDLE && !isWalking()) {
            return false;
        }
        state = State.SLEEPING;
        return true;
    }

    boolean beginTalking() {
        // Dragging has priority: a new message must not interrupt an active grab.
        if (state == State.GRABBING) {
            return false;
        }
        state = State.TALKING;
        return true;
    }

    boolean canShowForegroundReaction() {
        return state != State.GRABBING && state != State.TALKING;
    }

    boolean releaseGrabToIdle() {
        if (state != State.GRABBING) {
            return false;
        }
        state = State.IDLE;
        return true;
    }

    boolean finishWalkingToIdle() {
        if (!isWalking()) {
            return false;
        }
        state = State.IDLE;
        return true;
    }

    boolean finishTalkingToIdle() {
        if (state != State.TALKING) {
            return false;
        }
        state = State.IDLE;
        return true;
    }

    void resetToIdle() {
        state = State.IDLE;
    }

    private boolean isWalking() {
        return state == State.WALKING_LEFT
                || state == State.WALKING_RIGHT
                || state == State.WALKING_UP
                || state == State.WALKING_DOWN;
    }
}
