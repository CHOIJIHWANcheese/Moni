package com.moni.app.menu;

/** Identifiers and labels for the first-stage Moni control-panel actions. */
public enum MoniMenuAction {
    STICKY_NOTE("스티커 메모"),
    FOCUS_TIMER("집중 타이머"),
    SCREEN_CAPTURE("화면 캡처"),
    SETTINGS("설정"),
    SUMMON_MONI("이리 와 모니"),
    SEND_HOME("집에 가 모니"),
    CHAT("모니와 대화하기"),
    EXIT("종료");

    private final String displayName;

    MoniMenuAction(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
