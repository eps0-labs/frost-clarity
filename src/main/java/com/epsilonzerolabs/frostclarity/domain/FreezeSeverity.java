package com.epsilonzerolabs.frostclarity.domain;

/**
 * Discrete severity tiers representing how close an entity is to taking freeze damage.
 *
 * <ul>
 *     <li>{@link #NONE}: Not freezing ({@code ticksFrozen <= 0}).</li>
 *     <li>{@link #CHILLING}: Actively accumulating frost below the critical threshold ({@code 0 < progress < 0.70}).</li>
 *     <li>{@link #CRITICAL}: Approaching full freeze ({@code 0.70 <= progress < 1.0}).</li>
 *     <li>{@link #DAMAGING}: Fully frozen ({@code ticksFrozen >= ticksRequiredToFreeze}), eligible for freeze damage.</li>
 * </ul>
 */
public enum FreezeSeverity {
    NONE,
    CHILLING,
    CRITICAL,
    DAMAGING
}
