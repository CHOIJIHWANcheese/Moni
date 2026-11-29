package com.moni.app.ui;

import java.util.Locale;
import java.util.Objects;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.layout.Region;

/** Shared visual styles for Moni utility windows. */
public final class MoniWindowTheme {
    public static final String DEFAULT_POPUP_COLOR = "#BEEAF8";
    public static final String BUTTON_STYLE = "-fx-background-color: white; -fx-border-color: #07162F; "
            + "-fx-border-radius: 0; -fx-background-radius: 0; -fx-font-weight: bold;";
    private static final StringProperty popupColor = new SimpleStringProperty(DEFAULT_POPUP_COLOR);

    private MoniWindowTheme() {
    }

    public static void setPopupColor(String colorHex) {
        String checkedColor = Objects.requireNonNull(colorHex, "colorHex must not be null")
                .toUpperCase(Locale.ROOT);
        if (!checkedColor.matches("#[0-9A-F]{6}")) {
            throw new IllegalArgumentException("colorHex must use #RRGGBB format");
        }
        popupColor.set(checkedColor);
    }

    public static void bindPanel(Region panel) {
        Objects.requireNonNull(panel, "panel must not be null");
        panel.styleProperty().bind(Bindings.createStringBinding(
                () -> "-fx-background-color: " + popupColor.get() + "; "
                        + "-fx-border-color: #07162F; -fx-border-width: 2; "
                        + "-fx-font-family: 'Malgun Gothic';",
                popupColor
        ));
    }
}
