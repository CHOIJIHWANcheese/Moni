package com.moni.app.asset;

import java.util.Objects;

import javafx.scene.image.Image;

/** The eight sprite sheets required to render every current Moni state. */
public record MoniAssetSet(
        Image idle,
        Image grab,
        Image walkLeft,
        Image walkRight,
        Image walkUp,
        Image walkDown,
        Image sleep,
        Image talk
) {
    public MoniAssetSet {
        Objects.requireNonNull(idle, "idle must not be null");
        Objects.requireNonNull(grab, "grab must not be null");
        Objects.requireNonNull(walkLeft, "walkLeft must not be null");
        Objects.requireNonNull(walkRight, "walkRight must not be null");
        Objects.requireNonNull(walkUp, "walkUp must not be null");
        Objects.requireNonNull(walkDown, "walkDown must not be null");
        Objects.requireNonNull(sleep, "sleep must not be null");
        Objects.requireNonNull(talk, "talk must not be null");
    }
}
