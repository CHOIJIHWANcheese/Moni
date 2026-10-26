package com.moni.app.foreground;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Maps supported foreground executable names to Moni's output-only reactions. */
public final class ForegroundReactionRules {
    private static final Map<String, String> REACTIONS = Map.ofEntries(
            Map.entry("code.exe", "개발 중이구나! 막히면 불러줘."),
            Map.entry("idea64.exe", "개발 중이구나! 막히면 불러줘."),
            Map.entry("devenv.exe", "개발 중이구나! 막히면 불러줘."),
            Map.entry("chrome.exe", "인터넷을 살펴보고 있네."),
            Map.entry("msedge.exe", "인터넷을 살펴보고 있네."),
            Map.entry("firefox.exe", "인터넷을 살펴보고 있네."),
            Map.entry("explorer.exe", "파일을 정리하는 중이야?"),
            Map.entry("notepad.exe", "문서를 작성하고 있구나."),
            Map.entry("winword.exe", "문서를 작성하고 있구나."),
            Map.entry("windowsterminal.exe", "명령어를 입력하는 중이네."),
            Map.entry("powershell.exe", "명령어를 입력하는 중이네."),
            Map.entry("pwsh.exe", "명령어를 입력하는 중이네."),
            Map.entry("cmd.exe", "명령어를 입력하는 중이네.")
    );

    public Optional<String> reactionFor(String executableName) {
        return Optional.ofNullable(REACTIONS.get(normalizeExecutableName(executableName)));
    }

    static String normalizeExecutableName(String executableName) {
        return executableName == null ? "" : executableName.toLowerCase(Locale.ROOT);
    }
}
