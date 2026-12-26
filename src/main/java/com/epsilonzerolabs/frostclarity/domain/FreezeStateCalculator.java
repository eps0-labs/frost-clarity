package com.epsilonzerolabs.frostclarity.domain;

/**
 * Pure-Java domain calculator for freeze progression, severity bands, time-to-damage,
 * and frost overlay alpha scaling.
 *
 * <p>Intentionally has zero Minecraft or Fabric dependencies so all math is fast and
 * deterministic under JUnit 5.</p>
 */
public final class FreezeStateCalculator {
    /** Vanilla Minecraft default ticks required to become fully frozen (7.0 seconds at 20 TPS). */
    public static final int DEFAULT_TICKS_REQUIRED_TO_FREEZE = 140;

    /** Standard Minecraft simulation tick rate used to convert remaining ticks to seconds. */
    public static final float TICKS_PER_SECOND = 20.0f;

    /** Normalized progress threshold at which severity escalates from {@link FreezeSeverity#CHILLING} to {@link FreezeSeverity#CRITICAL}. */
    public static final float CRITICAL_THRESHOLD = 0.70f;

    private FreezeStateCalculator() {
    }

    /**
     * Computes a {@link FreezeSnapshot} using the vanilla default of {@value #DEFAULT_TICKS_REQUIRED_TO_FREEZE} required ticks.
     */
    public static FreezeSnapshot calculate(int ticksFrozen) {
        return calculate(ticksFrozen, DEFAULT_TICKS_REQUIRED_TO_FREEZE);
    }

    /**
     * Computes a defensively sanitized {@link FreezeSnapshot} from raw freeze tick inputs.
     *
     * <p>Edge cases:</p>
     * <ul>
     *     <li>{@code ticksFrozen <= 0}: returns {@link FreezeSeverity#NONE} with {@code progress = 0.0f}.</li>
     *     <li>{@code ticksRequiredToFreeze <= 0} with {@code ticksFrozen > 0}: avoids division by zero and
     *         returns {@link FreezeSeverity#DAMAGING} with {@code progress = 1.0f} and {@code secondsUntilDamage = 0.0f}.</li>
     *     <li>{@code ticksFrozen > ticksRequiredToFreeze}: clamps {@code progress} strictly to {@code 1.0f}
     *         and returns {@code secondsUntilDamage = 0.0f}.</li>
     * </ul>
     */
    public static FreezeSnapshot calculate(int ticksFrozen, int ticksRequiredToFreeze) {
        int sanitizedFrozen = Math.max(0, ticksFrozen);
        int sanitizedRequired = Math.max(0, ticksRequiredToFreeze);

        if (sanitizedFrozen == 0) {
            float secondsUntilDamage = sanitizedRequired / TICKS_PER_SECOND;
            return new FreezeSnapshot(
                    0,
                    sanitizedRequired,
                    0.0f,
                    0,
                    sanitizedRequired,
                    secondsUntilDamage,
                    FreezeSeverity.NONE
            );
        }

        if (sanitizedRequired == 0 || sanitizedFrozen >= sanitizedRequired) {
            return new FreezeSnapshot(
                    sanitizedFrozen,
                    sanitizedRequired,
                    1.0f,
                    100,
                    0,
                    0.0f,
                    FreezeSeverity.DAMAGING
            );
        }

        float rawProgress = (float) sanitizedFrozen / (float) sanitizedRequired;
        float progress = Math.clamp(rawProgress, 0.0f, 1.0f);
        int percentage = Math.min(99, Math.round(progress * 100.0f));
        int ticksUntilDamage = sanitizedRequired - sanitizedFrozen;
        float secondsUntilDamage = ticksUntilDamage / TICKS_PER_SECOND;

        FreezeSeverity severity = progress >= CRITICAL_THRESHOLD
                ? FreezeSeverity.CRITICAL
                : FreezeSeverity.CHILLING;

        return new FreezeSnapshot(
                sanitizedFrozen,
                sanitizedRequired,
                progress,
                percentage,
                ticksUntilDamage,
                secondsUntilDamage,
                severity
        );
    }

    /**
     * Computes the effective frost overlay alpha by scaling vanilla's freeze alpha with the configured opacity.
     * Returns {@code 0.0f} when the overlay should be skipped completely.
     */
    public static float calculateOverlayAlpha(float vanillaAlpha, float configuredOpacity) {
        if (!Float.isFinite(vanillaAlpha) || !Float.isFinite(configuredOpacity)) {
            return 0.0f;
        }
        float clampedVanilla = Math.clamp(vanillaAlpha, 0.0f, 1.0f);
        float clampedOpacity = Math.clamp(configuredOpacity, 0.0f, 1.0f);
        if (clampedVanilla == 0.0f || clampedOpacity == 0.0f) {
            return 0.0f;
        }
        return Math.clamp(clampedVanilla * clampedOpacity, 0.0f, 1.0f);
    }
}
