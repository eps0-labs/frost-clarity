package com.epsilonzerolabs.frostclarity.domain;

import java.util.Objects;

/**
 * Immutable pure-Java snapshot of an entity's freeze progression for HUD presentation.
 *
 * @param frozenTicks        sanitized non-negative frozen tick count
 * @param requiredTicks      sanitized non-negative ticks required to reach full freeze
 * @param progress           clamped normalized freeze progress in {@code [0.0f, 1.0f]}
 * @param percentage         display percentage in {@code [0, 100]}
 * @param ticksUntilDamage   remaining ticks until full freeze ({@code 0} once fully frozen)
 * @param secondsUntilDamage remaining seconds until full freeze at 20 TPS ({@code 0.0f} once fully frozen)
 * @param severity           computed {@link FreezeSeverity} band
 */
public record FreezeSnapshot(
        int frozenTicks,
        int requiredTicks,
        float progress,
        int percentage,
        int ticksUntilDamage,
        float secondsUntilDamage,
        FreezeSeverity severity
) {
    public FreezeSnapshot {
        Objects.requireNonNull(severity, "severity must not be null");
        frozenTicks = Math.max(0, frozenTicks);
        requiredTicks = Math.max(0, requiredTicks);
        progress = Float.isFinite(progress) ? Math.clamp(progress, 0.0f, 1.0f) : 0.0f;
        percentage = Math.clamp(percentage, 0, 100);
        ticksUntilDamage = Math.max(0, ticksUntilDamage);
        secondsUntilDamage = Float.isFinite(secondsUntilDamage) ? Math.max(0.0f, secondsUntilDamage) : 0.0f;
    }

    /**
     * @return {@code true} when freezing is active and the freeze HUD indicator should be displayed ({@code frozenTicks > 0})
     */
    public boolean active() {
        return frozenTicks > 0;
    }

    /**
     * @return {@code true} when the freeze HUD indicator should be displayed ({@code frozenTicks > 0})
     */
    public boolean isVisible() {
        return active();
    }

    /**
     * @return {@code true} when the entity has reached full freeze and is in the damage tier
     */
    public boolean isFullyFrozen() {
        return severity == FreezeSeverity.DAMAGING;
    }

    /**
     * Computes remaining time until damage in whole tenths of a second using integer math
     * {@code (ticksUntilDamage + 1) / 2}. Each {@code 0.1s} step lasts an exact 2 ticks (100 ms),
     * avoiding IEEE-754 float rounding jitter, and {@code 1} remaining tick still reports {@code 1} ({@code 0.1s}).
     */
    public int tenthsUntilDamage() {
        return (ticksUntilDamage + 1) / 2;
    }

    /**
     * Formats {@link #tenthsUntilDamage()} as {@code "S.T"} (for example {@code "7.0"} or {@code "0.1"})
     * using pure integer division/modulo without locale-dependent floating-point formatting.
     */
    public String formattedSecondsUntilDamage() {
        int tenths = tenthsUntilDamage();
        return (tenths / 10) + "." + (tenths % 10);
    }
}
