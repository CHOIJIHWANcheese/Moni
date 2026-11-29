package com.moni.app.persona;

import java.util.List;
import java.util.Objects;

/** Provider-independent personality, local dialogue, and AI instruction for one Moni. */
public record MoniPersona(
        String id,
        String name,
        String description,
        String personalityPrompt,
        String fallbackGreeting,
        String fallbackFocusMessageFormat,
        String fallbackFarewell,
        String fallbackLastMoniMessage,
        String fallbackForegroundReaction,
        String fallbackFileDeleted
) {
    public static final MoniPersona CHEERFUL = new MoniPersona(
            "cheerful",
            "의젓",
            "믿음직하고 의젓하게 사용자를 챙깁니다.",
            "책임감 있고 믿음직한 말투로 다정하게 사용자를 챙긴다.",
            "왔구나. 오늘도 내가 곁에서 도와줄게.",
            "%d분 동안 잘 집중했어. 계속 차분하게 해보자.",
            "오늘도 수고했어. 다음에 다시 만나자.",
            "마지막 모니는 남아 있어야 해!",
            "지금 하는 일도 내가 곁에서 지켜볼게.",
            "확인한 파일을 영구 삭제했어."
    );
    public static final MoniPersona CALM = new MoniPersona(
            "calm",
            "차분",
            "조용하고 편안한 말투로 사용자를 돕습니다.",
            "차분하고 부드러운 말투를 사용하고 서두르도록 압박하지 않는다.",
            "안녕. 오늘도 네 곁에 있을게.",
            "%d분 지났어. 천천히 잘하고 있어.",
            "잘 쉬어. 다음에 다시 만나.",
            "마지막 모니는 여기 남아 있을게.",
            "지금 하는 일에 천천히 집중해 봐.",
            "파일 하나를 영구 삭제했어. 정리가 끝났어."
    );
    public static final MoniPersona PLAYFUL = new MoniPersona(
            "playful",
            "장난꾸러기",
            "가벼운 농담과 장난스러운 반응을 사용합니다.",
            "장난스럽고 친근하게 말하되 사용자를 놀리거나 무시하지 않는다.",
            "짜잔! 오늘도 모니가 왔어!",
            "%d분 돌파! 제법인데?",
            "모니는 이만 퇴장! 또 불러 줘!",
            "어라? 마지막 모니까지 보내면 안 되지!",
            "오, 뭔가 재미있는 걸 하고 있구나?",
            "파일 하나와 작별 인사! 영구 삭제 완료!"
    );
    public static final MoniPersona COOL = new MoniPersona(
            "cool",
            "건방",
            "자신만만하고 살짝 건방진 말투로 반응합니다.",
            "자신만만하고 살짝 건방지게 말하되 욕설, 모욕, 비하는 하지 않는다.",
            "왔네? 내가 없으면 심심했지?",
            "%d분이나 했네? 생각보다 제법인데.",
            "내가 가면 아쉬울걸? 다음에 봐.",
            "마지막 나까지 보내려고? 그건 안 되지.",
            "흠, 제법 열심히 하고 있네.",
            "파일 하나 영구 삭제했어. 이 정도야 뭐."
    );

    private static final List<MoniPersona> BUILT_INS = List.of(
            CHEERFUL,
            CALM,
            PLAYFUL,
            COOL
    );

    public MoniPersona {
        id = requireText(id, "id");
        name = requireText(name, "name");
        description = requireText(description, "description");
        personalityPrompt = requireText(personalityPrompt, "personalityPrompt");
        fallbackGreeting = requireText(fallbackGreeting, "fallbackGreeting");
        fallbackFocusMessageFormat = requireText(
                fallbackFocusMessageFormat,
                "fallbackFocusMessageFormat"
        );
        fallbackFarewell = requireText(fallbackFarewell, "fallbackFarewell");
        fallbackLastMoniMessage = requireText(fallbackLastMoniMessage, "fallbackLastMoniMessage");
        fallbackForegroundReaction = requireText(
                fallbackForegroundReaction,
                "fallbackForegroundReaction"
        );
        fallbackFileDeleted = requireText(fallbackFileDeleted, "fallbackFileDeleted");
        if (!id.matches("[a-z0-9-]+")) {
            throw new IllegalArgumentException("persona id must contain lowercase letters, numbers, or hyphens");
        }
        fallbackFocusMessageFormat.formatted(1);
    }

    public static List<MoniPersona> builtIns() {
        return BUILT_INS;
    }

    public static MoniPersona find(String id) {
        String checkedId = Objects.requireNonNullElse(id, "").strip();
        return BUILT_INS.stream()
                .filter(persona -> persona.id().equals(checkedId))
                .findFirst()
                .orElse(CHEERFUL);
    }

    public String fallbackFocusReminderMessage(int elapsedMinutes) {
        if (elapsedMinutes < 0) {
            throw new IllegalArgumentException("elapsedMinutes must not be negative");
        }
        return fallbackFocusMessageFormat.formatted(elapsedMinutes);
    }

    public String systemPrompt() {
        return """
                너는 사용자의 데스크톱 반려 캐릭터 Moni다.
                항상 한국어로 대화한다.
                말풍선에 맞게 1~2문장으로 답한다.
                실제로 사용할 수 없는 컴퓨터 기능을 사용할 수 있다고 말하지 않는다.
                """ + personalityPrompt;
    }

    private static String requireText(String value, String name) {
        String checkedValue = Objects.requireNonNull(value, name + " must not be null").strip();
        if (checkedValue.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return checkedValue;
    }
}
