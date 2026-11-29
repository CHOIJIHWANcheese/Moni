package com.moni.app.speech;

import java.net.URL;
import java.util.Objects;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/** Pixel-styled, output-only speech bubble content for a transparent Popup. */
public final class SpeechBubbleView extends Pane {
    public static final int WIDTH = 220;
    public static final int MIN_HEIGHT = 110;
    private static final String BACKGROUND_RESOURCE = "/ui/moni_speech_bubble.png";
    private static final int TOP_SLICE_HEIGHT = 32;
    private static final int BOTTOM_SLICE_HEIGHT = 42;
    private static final int BODY_TOP_INSET = 29;
    private static final int BODY_BOTTOM_INSET = 37;
    private static final int TEXT_VERTICAL_PADDING = 9;
    private static final int TEXT_LEFT = 22;
    private static final int TEXT_RIGHT = 22;
    private static final Color TEXT_COLOR = Color.rgb(54, 43, 34);
    private static final Font TEXT_FONT = Font.font("Malgun Gothic", 14);

    private final Image backgroundImage = loadBackground();
    private final Canvas background = new Canvas(WIDTH, MIN_HEIGHT);
    private final Text dialogueText = createDialogueText();
    private int currentHeight = MIN_HEIGHT;
    private SpeechBubblePosition.Placement currentPlacement = SpeechBubblePosition.Placement.ABOVE;

    public SpeechBubbleView() {
        drawBackground();

        dialogueText.setFill(TEXT_COLOR);
        dialogueText.setLayoutX(TEXT_LEFT);
        getChildren().addAll(background, dialogueText);
        applyCurrentSize();
        positionDialogue();
    }

    public void setMessage(String message) {
        dialogueText.setText(normalizeMessage(message));
        currentHeight = heightForText(dialogueText);

        background.setHeight(currentHeight);
        drawBackground();
        applyCurrentSize();
        setPlacement(currentPlacement);
    }

    public void setPlacement(SpeechBubblePosition.Placement placement) {
        currentPlacement = Objects.requireNonNull(placement, "placement must not be null");
        boolean flipHorizontally = placement == SpeechBubblePosition.Placement.RIGHT;
        boolean flipVertically = placement == SpeechBubblePosition.Placement.BELOW;
        background.setScaleX(flipHorizontally ? -1 : 1);
        background.setTranslateX(flipHorizontally ? WIDTH : 0);
        background.setScaleY(flipVertically ? -1 : 1);
        positionDialogue();
    }

    public int width() {
        return WIDTH;
    }

    public int height() {
        return currentHeight;
    }

    static int heightForMessage(String message) {
        Text text = createDialogueText();
        text.setText(normalizeMessage(message));
        return heightForText(text);
    }

    private static int heightForText(Text text) {
        int requiredHeight = (int) Math.ceil(
                BODY_TOP_INSET + BODY_BOTTOM_INSET + 2 * TEXT_VERTICAL_PADDING
                        + text.getLayoutBounds().getHeight()
        );
        return Math.max(MIN_HEIGHT, requiredHeight);
    }

    static String normalizeMessage(String message) {
        return Objects.requireNonNullElse(message, "")
                .replaceAll("\\s+", " ")
                .strip();
    }

    private void drawBackground() {
        double sourceWidth = backgroundImage.getWidth();
        double sourceHeight = backgroundImage.getHeight();
        double sourceTop = sourceHeight * TOP_SLICE_HEIGHT / MIN_HEIGHT;
        double sourceBottom = sourceHeight * BOTTOM_SLICE_HEIGHT / MIN_HEIGHT;
        double sourceMiddle = sourceHeight - sourceTop - sourceBottom;
        double targetMiddle = currentHeight - TOP_SLICE_HEIGHT - BOTTOM_SLICE_HEIGHT;

        GraphicsContext graphics = background.getGraphicsContext2D();
        graphics.setImageSmoothing(false);
        graphics.clearRect(0, 0, WIDTH, currentHeight);
        graphics.drawImage(
                backgroundImage,
                0, 0, sourceWidth, sourceTop,
                0, 0, WIDTH, TOP_SLICE_HEIGHT
        );
        graphics.drawImage(
                backgroundImage,
                0, sourceTop, sourceWidth, sourceMiddle,
                0, TOP_SLICE_HEIGHT, WIDTH, targetMiddle
        );
        graphics.drawImage(
                backgroundImage,
                0, sourceHeight - sourceBottom, sourceWidth, sourceBottom,
                0, currentHeight - BOTTOM_SLICE_HEIGHT, WIDTH, BOTTOM_SLICE_HEIGHT
        );
    }

    private void applyCurrentSize() {
        setMinSize(WIDTH, currentHeight);
        setPrefSize(WIDTH, currentHeight);
        setMaxSize(WIDTH, currentHeight);
        resize(WIDTH, currentHeight);

        requestLayout();
    }

    private void positionDialogue() {
        double bodyTop = currentPlacement == SpeechBubblePosition.Placement.BELOW
                ? BODY_BOTTOM_INSET : BODY_TOP_INSET;
        double bodyHeight = currentHeight - BODY_TOP_INSET - BODY_BOTTOM_INSET;
        double textHeight = dialogueText.getLayoutBounds().getHeight();
        dialogueText.setLayoutY(bodyTop + (bodyHeight - textHeight) / 2);
    }

    private static Text createDialogueText() {
        Text text = new Text();
        text.setFont(TEXT_FONT);
        text.setTextOrigin(VPos.TOP);
        text.setWrappingWidth(WIDTH - TEXT_LEFT - TEXT_RIGHT);
        return text;
    }

    private static Image loadBackground() {
        URL resource = SpeechBubbleView.class.getResource(BACKGROUND_RESOURCE);
        if (resource == null) {
            throw new IllegalStateException("Required speech bubble asset is missing from the classpath: "
                    + BACKGROUND_RESOURCE);
        }

        Image image = new Image(resource.toExternalForm());
        if (image.isError()) {
            throw new IllegalStateException("Failed to load speech bubble asset from classpath resource "
                    + BACKGROUND_RESOURCE, image.getException());
        }
        return image;
    }
}
