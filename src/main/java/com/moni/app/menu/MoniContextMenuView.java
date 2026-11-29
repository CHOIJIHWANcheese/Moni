package com.moni.app.menu;

import java.util.Objects;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Pixel-styled visual component for the Moni control panel. */
public final class MoniContextMenuView extends Group {
    public static final double WIDTH = 208;
    private static final double BUTTONS_TOP = 44;
    private static final double BUTTON_HEIGHT = 32;
    private static final double BUTTON_GAP = 3;
    private static final double BOTTOM_MARGIN = 14;
    private static final int ACTION_COUNT = MoniMenuAction.values().length;
    public static final double HEIGHT = BUTTONS_TOP + ACTION_COUNT * BUTTON_HEIGHT
            + (ACTION_COUNT - 1) * BUTTON_GAP + BOTTOM_MARGIN;

    private static final Color PANEL_COLOR = Color.web("#BEEAF8");
    private static final Color TITLE_COLOR = Color.web("#75ECF2");
    private static final Color BUTTON_COLOR = Color.web("#FFFFFF");
    private static final Color HOVER_COLOR = Color.web("#BEEAF8");
    private static final Color BORDER_COLOR = Color.web("#07162F");
    private static final Color ACCENT_COLOR = Color.web("#00DDEA");
    private static final String NORMAL_BUTTON_STYLE = "-fx-background-color: #FFFFFF; -fx-background-radius: 0; "
            + "-fx-border-color: #07162F; -fx-border-width: 1; -fx-border-radius: 0; -fx-padding: 0;";
    private static final String HOVER_BUTTON_STYLE = "-fx-background-color: #BEEAF8; -fx-background-radius: 0; "
            + "-fx-border-color: #07162F; -fx-border-width: 1; -fx-border-radius: 0; -fx-padding: 0;";

    private Consumer<MoniMenuAction> actionHandler = action -> { };

    public MoniContextMenuView() {
        Canvas chrome = new Canvas(WIDTH, HEIGHT);
        drawChrome(chrome.getGraphicsContext2D());

        Label title = new Label("MONI MENU");
        title.setLayoutX(12);
        title.setLayoutY(8);
        title.setTextFill(BORDER_COLOR);
        title.setFont(Font.font("Consolas", FontWeight.BOLD, 14));

        VBox buttons = new VBox(BUTTON_GAP);
        buttons.setLayoutX(8);
        buttons.setLayoutY(BUTTONS_TOP);
        for (MoniMenuAction action : MoniMenuAction.values()) {
            buttons.getChildren().add(createButton(action));
        }

        getChildren().addAll(chrome, title, buttons);
    }

    public void setOnAction(Consumer<MoniMenuAction> actionHandler) {
        this.actionHandler = Objects.requireNonNull(actionHandler, "actionHandler must not be null");
    }

    private Button createButton(MoniMenuAction action) {
        PixelIcon icon = new PixelIcon(action);
        Label label = new Label(action.displayName());
        label.setTextFill(BORDER_COLOR);
        label.setFont(Font.font("Malgun Gothic", FontWeight.BOLD, 12));

        HBox content = new HBox(8, icon, label);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, 8, 0, 8));
        content.setMouseTransparent(true);

        Button button = new Button();
        button.setGraphic(content);
        button.setPrefSize(192, BUTTON_HEIGHT);
        button.setMinSize(192, BUTTON_HEIGHT);
        button.setMaxSize(192, BUTTON_HEIGHT);
        button.setFocusTraversable(false);
        button.setStyle(NORMAL_BUTTON_STYLE);
        button.setOnMouseEntered(event -> button.setStyle(HOVER_BUTTON_STYLE));
        button.setOnMouseExited(event -> {
            button.setStyle(NORMAL_BUTTON_STYLE);
            button.setTranslateY(0);
        });
        button.setOnMousePressed(event -> button.setTranslateY(1));
        button.setOnMouseReleased(event -> button.setTranslateY(0));
        button.setOnAction(event -> actionHandler.accept(action));
        return button;
    }

    private static void drawChrome(GraphicsContext graphics) {
        graphics.setFill(BORDER_COLOR);
        graphics.fillRect(4, 0, WIDTH - 8, HEIGHT);
        graphics.fillRect(0, 4, WIDTH, HEIGHT - 8);

        graphics.setFill(PANEL_COLOR);
        graphics.fillRect(5, 4, WIDTH - 10, HEIGHT - 8);
        graphics.fillRect(4, 5, WIDTH - 8, HEIGHT - 10);

        graphics.setFill(TITLE_COLOR);
        graphics.fillRect(5, 5, WIDTH - 10, 31);
        graphics.setFill(ACCENT_COLOR);
        graphics.fillRect(8, 32, WIDTH - 16, 2);
    }

    /** Draws a fixed 16px, low-colour icon rather than relying on system icon fonts. */
    private static final class PixelIcon extends Canvas {
        private PixelIcon(MoniMenuAction action) {
            super(16, 16);
            draw(getGraphicsContext2D(), action);
        }

        private static void draw(GraphicsContext graphics, MoniMenuAction action) {
            graphics.setImageSmoothing(false);
            graphics.setFill(BORDER_COLOR);
            switch (action) {
                case STICKY_NOTE -> drawStickyNote(graphics);
                case FOCUS_TIMER -> drawTimer(graphics);
                case SCREEN_CAPTURE -> drawCamera(graphics);
                case SETTINGS -> drawGear(graphics);
                case SUMMON_MONI -> drawMoniFace(graphics);
                case SEND_HOME -> drawHome(graphics);
                case CHAT -> drawChat(graphics);
                case EXIT -> drawPower(graphics);
            }
        }

        private static void drawStickyNote(GraphicsContext graphics) {
            graphics.fillRect(2, 1, 11, 13);
            graphics.setFill(ACCENT_COLOR);
            graphics.fillRect(4, 3, 7, 2);
            graphics.fillRect(4, 7, 5, 1);
            graphics.setFill(BORDER_COLOR);
            graphics.fillRect(10, 11, 3, 3);
        }

        private static void drawTimer(GraphicsContext graphics) {
            graphics.fillRect(3, 3, 10, 10);
            graphics.fillRect(6, 1, 4, 2);
            graphics.setFill(TITLE_COLOR);
            graphics.fillRect(5, 5, 6, 6);
            graphics.setFill(BORDER_COLOR);
            graphics.fillRect(7, 6, 1, 3);
            graphics.fillRect(8, 8, 2, 1);
        }

        private static void drawCamera(GraphicsContext graphics) {
            graphics.fillRect(1, 4, 14, 9);
            graphics.fillRect(5, 2, 5, 2);
            graphics.setFill(BUTTON_COLOR);
            graphics.fillRect(5, 6, 6, 5);
            graphics.setFill(ACCENT_COLOR);
            graphics.fillRect(7, 7, 2, 2);
        }

        private static void drawGear(GraphicsContext graphics) {
            graphics.fillRect(5, 1, 6, 14);
            graphics.fillRect(1, 5, 14, 6);
            graphics.fillRect(3, 3, 10, 10);
            graphics.setFill(BUTTON_COLOR);
            graphics.fillRect(6, 6, 4, 4);
        }

        private static void drawMoniFace(GraphicsContext graphics) {
            graphics.fillRect(2, 4, 12, 9);
            graphics.fillRect(4, 2, 2, 2);
            graphics.fillRect(10, 2, 2, 2);
            graphics.setFill(ACCENT_COLOR);
            graphics.fillRect(4, 7, 2, 2);
            graphics.fillRect(10, 7, 2, 2);
            graphics.fillRect(6, 10, 4, 1);
        }

        private static void drawHome(GraphicsContext graphics) {
            graphics.fillRect(7, 1, 2, 2);
            graphics.fillRect(5, 3, 6, 2);
            graphics.fillRect(3, 5, 10, 2);
            graphics.fillRect(2, 7, 12, 2);
            graphics.fillRect(3, 9, 10, 6);
            graphics.setFill(BUTTON_COLOR);
            graphics.fillRect(7, 10, 3, 5);
        }

        private static void drawChat(GraphicsContext graphics) {
            graphics.fillRect(1, 2, 14, 10);
            graphics.fillRect(4, 12, 2, 2);
            graphics.setFill(BUTTON_COLOR);
            graphics.fillRect(2, 3, 12, 8);
            graphics.setFill(ACCENT_COLOR);
            graphics.fillRect(4, 6, 8, 2);
        }

        private static void drawPower(GraphicsContext graphics) {
            graphics.fillRect(7, 1, 2, 7);
            graphics.fillRect(4, 4, 2, 2);
            graphics.fillRect(10, 4, 2, 2);
            graphics.fillRect(2, 6, 2, 5);
            graphics.fillRect(12, 6, 2, 5);
            graphics.fillRect(4, 11, 2, 2);
            graphics.fillRect(10, 11, 2, 2);
            graphics.fillRect(6, 13, 4, 2);
        }
    }
}
