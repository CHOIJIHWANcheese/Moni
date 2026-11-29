package com.moni.app.foreground;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ForegroundReactionRulesTest {
    private final ForegroundReactionRules rules = new ForegroundReactionRules();

    @Test
    void matchesExecutableNamesWithoutCaseSensitivity() {
        assertEquals("사용자가 Visual Studio Code로 개발 중이다. 짧게 반응해라.", rules.contextFor("cOdE.eXe").orElseThrow());
        assertEquals("사용자가 Word에서 문서를 작성 중이다. 짧게 반응해라.", rules.contextFor("WINWORD.EXE").orElseThrow());
    }

    @Test
    void returnsConfiguredReactionsForEverySupportedProgram() {
        assertTrue(rules.contextFor("Code.exe").orElseThrow().contains("Visual Studio Code"));
        assertTrue(rules.contextFor("idea64.exe").orElseThrow().contains("IntelliJ IDEA"));
        assertTrue(rules.contextFor("devenv.exe").orElseThrow().contains("Visual Studio"));
        assertTrue(rules.contextFor("chrome.exe").orElseThrow().contains("Chrome"));
        assertTrue(rules.contextFor("msedge.exe").orElseThrow().contains("Edge"));
        assertTrue(rules.contextFor("firefox.exe").orElseThrow().contains("Firefox"));
        assertTrue(rules.contextFor("explorer.exe").orElseThrow().contains("파일 탐색기"));
        assertTrue(rules.contextFor("notepad.exe").orElseThrow().contains("메모장"));
        assertTrue(rules.contextFor("WINWORD.EXE").orElseThrow().contains("Word"));
        assertTrue(rules.contextFor("WindowsTerminal.exe").orElseThrow().contains("Windows Terminal"));
        assertTrue(rules.contextFor("powershell.exe").orElseThrow().contains("PowerShell"));
        assertTrue(rules.contextFor("pwsh.exe").orElseThrow().contains("PowerShell"));
        assertTrue(rules.contextFor("cmd.exe").orElseThrow().contains("명령 프롬프트"));
    }

    @Test
    void returnsEmptyForUnsupportedPrograms() {
        assertTrue(rules.contextFor("Moni.exe").isEmpty());
    }
}
