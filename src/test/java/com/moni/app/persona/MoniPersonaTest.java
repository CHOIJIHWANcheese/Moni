package com.moni.app.persona;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class MoniPersonaTest {
    @Test
    void fourBuiltInPersonasAreAvailable() {
        assertEquals(4, MoniPersona.builtIns().size());
    }

    @Test
    void builtInPersonasUseTheConfiguredDisplayOrderAndNames() {
        assertEquals(
                List.of("의젓", "차분", "장난꾸러기", "건방"),
                MoniPersona.builtIns().stream().map(MoniPersona::name).toList()
        );
    }

    @Test
    void focusReminderIncludesTheElapsedMinutes() {
        assertTrue(MoniPersona.PLAYFUL.fallbackFocusReminderMessage(25).contains("25분"));
    }

    @Test
    void systemPromptCombinesMoniRulesAndPersonality() {
        String prompt = MoniPersona.CALM.systemPrompt();

        assertTrue(prompt.contains("Moni"));
        assertTrue(prompt.contains("1~2문장"));
        assertFalse(prompt.contains("80자 이내"));
        assertTrue(prompt.contains(MoniPersona.CALM.personalityPrompt()));
    }

    @Test
    void unknownPersonaUsesTheCheerfulDefault() {
        assertEquals(MoniPersona.CHEERFUL, MoniPersona.find("missing"));
    }
}
