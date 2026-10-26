package com.moni.app.foreground;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ForegroundReactionRulesTest {
    private final ForegroundReactionRules rules = new ForegroundReactionRules();

    @Test
    void matchesExecutableNamesWithoutCaseSensitivity() {
        assertEquals("개발 중이구나! 막히면 불러줘.", rules.reactionFor("cOdE.eXe").orElseThrow());
        assertEquals("문서를 작성하고 있구나.", rules.reactionFor("WINWORD.EXE").orElseThrow());
    }

    @Test
    void returnsConfiguredReactionsForEverySupportedProgram() {
        assertEquals("개발 중이구나! 막히면 불러줘.", rules.reactionFor("Code.exe").orElseThrow());
        assertEquals("개발 중이구나! 막히면 불러줘.", rules.reactionFor("idea64.exe").orElseThrow());
        assertEquals("개발 중이구나! 막히면 불러줘.", rules.reactionFor("devenv.exe").orElseThrow());
        assertEquals("인터넷을 살펴보고 있네.", rules.reactionFor("chrome.exe").orElseThrow());
        assertEquals("인터넷을 살펴보고 있네.", rules.reactionFor("msedge.exe").orElseThrow());
        assertEquals("인터넷을 살펴보고 있네.", rules.reactionFor("firefox.exe").orElseThrow());
        assertEquals("파일을 정리하는 중이야?", rules.reactionFor("explorer.exe").orElseThrow());
        assertEquals("문서를 작성하고 있구나.", rules.reactionFor("notepad.exe").orElseThrow());
        assertEquals("문서를 작성하고 있구나.", rules.reactionFor("WINWORD.EXE").orElseThrow());
        assertEquals("명령어를 입력하는 중이네.", rules.reactionFor("WindowsTerminal.exe").orElseThrow());
        assertEquals("명령어를 입력하는 중이네.", rules.reactionFor("powershell.exe").orElseThrow());
        assertEquals("명령어를 입력하는 중이네.", rules.reactionFor("pwsh.exe").orElseThrow());
        assertEquals("명령어를 입력하는 중이네.", rules.reactionFor("cmd.exe").orElseThrow());
    }

    @Test
    void returnsEmptyForUnsupportedPrograms() {
        assertTrue(rules.reactionFor("Moni.exe").isEmpty());
    }
}
