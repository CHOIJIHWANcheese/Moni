package com.moni.app.foreground;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Maps supported foreground executable names to situation prompts for AI dialogue. */
public final class ForegroundReactionRules {
    private static final Map<String, String> SITUATIONS = Map.ofEntries(
            Map.entry("code.exe", "사용자가 Visual Studio Code로 개발 중이다. 짧게 반응해라."),
            Map.entry("idea64.exe", "사용자가 IntelliJ IDEA로 개발 중이다. 짧게 반응해라."),
            Map.entry("devenv.exe", "사용자가 Visual Studio로 개발 중이다. 짧게 반응해라."),
            Map.entry("chrome.exe", "사용자가 Chrome으로 인터넷을 보고 있다. 짧게 반응해라."),
            Map.entry("msedge.exe", "사용자가 Edge로 인터넷을 보고 있다. 짧게 반응해라."),
            Map.entry("firefox.exe", "사용자가 Firefox로 인터넷을 보고 있다. 짧게 반응해라."),
            Map.entry("explorer.exe", "사용자가 파일 탐색기를 사용 중이다. 짧게 반응해라."),
            Map.entry("notepad.exe", "사용자가 메모장에서 글을 작성 중이다. 짧게 반응해라."),
            Map.entry("winword.exe", "사용자가 Word에서 문서를 작성 중이다. 짧게 반응해라."),
            Map.entry("windowsterminal.exe", "사용자가 Windows Terminal을 사용 중이다. 짧게 반응해라."),
            Map.entry("powershell.exe", "사용자가 PowerShell을 사용 중이다. 짧게 반응해라."),
            Map.entry("pwsh.exe", "사용자가 PowerShell을 사용 중이다. 짧게 반응해라."),
            Map.entry("cmd.exe", "사용자가 명령 프롬프트를 사용 중이다. 짧게 반응해라.")
    );

    public Optional<String> contextFor(String executableName) {
        return Optional.ofNullable(SITUATIONS.get(normalizeExecutableName(executableName)));
    }

    static String normalizeExecutableName(String executableName) {
        return executableName == null ? "" : executableName.toLowerCase(Locale.ROOT);
    }
}
