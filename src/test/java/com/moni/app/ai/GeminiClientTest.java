package com.moni.app.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GeminiClientTest {
    @Test
    void lightweightGeminiModelIsSelected() {
        assertEquals("gemini-3.5-flash-lite", GeminiClient.MODEL);
    }

    @Test
    void blankApiKeyDoesNotStartANetworkRequest() {
        GeminiClient client = new GeminiClient();

        assertThrows(Exception.class, () -> client.testConnection(" ").get());
    }

    @Test
    void generateRequestEscapesPromptsAsJsonStrings() {
        String request = GeminiClient.createGenerateRequest(
                "따옴표 \"와 줄바꿈\n포함",
                "현재 상황"
        );

        assertTrue(request.contains("따옴표 \\\"와 줄바꿈\\n포함"));
        assertTrue(request.contains("\"system_instruction\""));
        assertFalse(request.contains("maxOutputTokens"));
    }

    @Test
    void dialogueTextIsReadFromGeminiResponse() {
        String response = """
                {
                  "candidates": [{
                    "content": {"parts": [{"text": "안녕!\\n오늘도 힘내!"}]}
                  }]
                }
                """;

        assertEquals("안녕!\n오늘도 힘내!", GeminiClient.parseDialogueResponse(response));
    }
}
