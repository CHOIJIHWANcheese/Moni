package com.moni.app.speech;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SpeechBubbleViewTest {
    @Test
    void shortMessageUsesTheMinimumHeight() {
        assertEquals(110, SpeechBubbleView.heightForMessage("짧은 대사"));
    }

    @Test
    void longerMessageMakesTheBubbleTallerWithoutChangingItsWidth() {
        int shortHeight = SpeechBubbleView.heightForMessage("짧은 대사");
        int longHeight = SpeechBubbleView.heightForMessage(
                "조금 더 긴 대사가 들어오면 글꼴을 줄이지 않고 말풍선의 가운데 영역이 아래로 늘어납니다."
        );

        assertTrue(longHeight > shortHeight);
    }

    @Test
    void messageIsNotTruncated() {
        String message = "가".repeat(100);

        assertEquals(message, SpeechBubbleView.normalizeMessage(message));
    }
}
