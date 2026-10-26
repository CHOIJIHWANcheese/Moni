package com.moni.app.foreground;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * Applies foreground-reaction rules and cooldowns without depending on JavaFX.
 * Callers decide how an accepted reaction is presented.
 */
public final class ForegroundReactionController {
    static final long STARTUP_SUPPRESSION_MILLIS = 6_000;
    static final long SAME_APPLICATION_COOLDOWN_MILLIS = 60_000;
    static final long DIFFERENT_APPLICATION_INTERVAL_MILLIS = 5_000;

    private final ForegroundReactionRules rules;
    private final LongSupplier currentTimeMillis;
    private final long startedAtMillis;
    private final Map<String, Long> lastReactionByExecutable = new HashMap<>();
    private Long lastReactionAtMillis;
    private boolean enabled = true;

    public ForegroundReactionController() {
        this(new ForegroundReactionRules(), System::currentTimeMillis);
    }

    ForegroundReactionController(ForegroundReactionRules rules, LongSupplier currentTimeMillis) {
        this.rules = Objects.requireNonNull(rules, "rules must not be null");
        this.currentTimeMillis = Objects.requireNonNull(currentTimeMillis, "currentTimeMillis must not be null");
        startedAtMillis = currentTimeMillis.getAsLong();
    }

    public synchronized void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public synchronized boolean isEnabled() {
        return enabled;
    }

    /**
     * Invokes {@code presenter} only when rules and cooldowns allow a reaction.
     * Cooldowns advance only after the presenter reports that the message was displayed.
     */
    public synchronized boolean requestReaction(String executableName, ReactionPresenter presenter) {
        Objects.requireNonNull(presenter, "presenter must not be null");

        long now = currentTimeMillis.getAsLong();
        if (!enabled || now - startedAtMillis < STARTUP_SUPPRESSION_MILLIS) {
            return false;
        }

        String normalizedName = ForegroundReactionRules.normalizeExecutableName(executableName);
        String message = rules.reactionFor(normalizedName).orElse(null);
        if (message == null || isCoolingDown(normalizedName, now)) {
            return false;
        }

        if (!presenter.show(message)) {
            return false;
        }

        lastReactionByExecutable.put(normalizedName, now);
        lastReactionAtMillis = now;
        return true;
    }

    private boolean isCoolingDown(String executableName, long now) {
        Long sameApplicationLastReaction = lastReactionByExecutable.get(executableName);
        if (sameApplicationLastReaction != null
                && now - sameApplicationLastReaction < SAME_APPLICATION_COOLDOWN_MILLIS) {
            return true;
        }
        return lastReactionAtMillis != null
                && now - lastReactionAtMillis < DIFFERENT_APPLICATION_INTERVAL_MILLIS;
    }

    @FunctionalInterface
    public interface ReactionPresenter {
        boolean show(String message);
    }
}
