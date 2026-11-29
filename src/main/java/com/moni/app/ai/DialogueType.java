package com.moni.app.ai;

/** Situations in which Moni may ask the configured AI to produce dialogue. */
public enum DialogueType {
    GREETING,
    FOCUS_REMINDER,
    FAREWELL,
    LAST_MONI_WARNING,
    FOREGROUND_APPLICATION,
    FILE_DELETED,
    CHAT
}
