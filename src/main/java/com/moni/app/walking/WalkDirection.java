package com.moni.app.walking;

/** One of the four screen-axis directions available to an automatic walk. */
public enum WalkDirection {
    LEFT(-1, 0),
    RIGHT(1, 0),
    UP(0, -1),
    DOWN(0, 1);

    private final int horizontalSign;
    private final int verticalSign;

    WalkDirection(int horizontalSign, int verticalSign) {
        this.horizontalSign = horizontalSign;
        this.verticalSign = verticalSign;
    }

    public int horizontalSign() {
        return horizontalSign;
    }

    public int verticalSign() {
        return verticalSign;
    }

    public boolean isHorizontal() {
        return verticalSign == 0;
    }
}
