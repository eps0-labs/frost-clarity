package com.epsilonzerolabs.frostclarity.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FreezeStateCalculatorTest {

    @Test
    void zeroFrozenTicksProducesNoneAndHiddenSnapshot() {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(0, 140);

        assertEquals(0, snapshot.frozenTicks());
        assertEquals(140, snapshot.requiredTicks());
        assertEquals(0.0f, snapshot.progress());
        assertEquals(0, snapshot.percentage());
        assertEquals(140, snapshot.ticksUntilDamage());
        assertEquals(7.0f, snapshot.secondsUntilDamage(), 1e-5f);
        assertEquals(FreezeSeverity.NONE, snapshot.severity());
        assertFalse(snapshot.active());
        assertFalse(snapshot.isVisible());
        assertFalse(snapshot.isFullyFrozen());
    }

    @Test
    void negativeFrozenTicksAreClampedToZero() {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(-25, 140);

        assertEquals(0, snapshot.frozenTicks());
        assertEquals(0.0f, snapshot.progress());
        assertEquals(0, snapshot.percentage());
        assertEquals(140, snapshot.ticksUntilDamage());
        assertEquals(7.0f, snapshot.secondsUntilDamage(), 1e-5f);
        assertEquals(FreezeSeverity.NONE, snapshot.severity());
        assertFalse(snapshot.isVisible());
    }

    @Test
    void chillingStateComputesAccurateProgressAndTimeUntilDamage() {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(70, 140);

        assertEquals(70, snapshot.frozenTicks());
        assertEquals(0.5f, snapshot.progress(), 1e-5f);
        assertEquals(50, snapshot.percentage());
        assertEquals(70, snapshot.ticksUntilDamage());
        assertEquals(3.5f, snapshot.secondsUntilDamage(), 1e-5f);
        assertEquals(FreezeSeverity.CHILLING, snapshot.severity());
        assertTrue(snapshot.active());
        assertTrue(snapshot.isVisible());
        assertFalse(snapshot.isFullyFrozen());
    }

    @Test
    void criticalThresholdTransitionOccursAtSeventyPercent() {
        FreezeSnapshot justBelow = FreezeStateCalculator.calculate(97, 140);
        FreezeSnapshot exactThreshold = FreezeStateCalculator.calculate(98, 140);
        FreezeSnapshot oneTickShort = FreezeStateCalculator.calculate(139, 140);

        assertEquals(FreezeSeverity.CHILLING, justBelow.severity());

        assertEquals(FreezeSeverity.CRITICAL, exactThreshold.severity());
        assertEquals(0.70f, exactThreshold.progress(), 1e-5f);
        assertEquals(70, exactThreshold.percentage());
        assertEquals(42, exactThreshold.ticksUntilDamage());
        assertEquals(2.1f, exactThreshold.secondsUntilDamage(), 1e-5f);

        assertEquals(FreezeSeverity.CRITICAL, oneTickShort.severity());
        assertEquals(99, oneTickShort.percentage());
        assertEquals(1, oneTickShort.ticksUntilDamage());
        assertEquals(0.05f, oneTickShort.secondsUntilDamage(), 1e-5f);
        assertFalse(oneTickShort.isFullyFrozen());
    }

    @Test
    void percentageNeverRoundsToHundredBeforeFullyFrozen() {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(999, 1000);

        assertEquals(FreezeSeverity.CRITICAL, snapshot.severity());
        assertEquals(99, snapshot.percentage());
        assertEquals(1, snapshot.ticksUntilDamage());
        assertFalse(snapshot.isFullyFrozen());
    }

    @Test
    void exactAndOverFrozenTicksClampToDamagingWithZeroSecondsLeft() {
        FreezeSnapshot exact = FreezeStateCalculator.calculate(140, 140);
        FreezeSnapshot over = FreezeStateCalculator.calculate(220, 140);

        assertEquals(1.0f, exact.progress());
        assertEquals(100, exact.percentage());
        assertEquals(0, exact.ticksUntilDamage());
        assertEquals(0.0f, exact.secondsUntilDamage());
        assertEquals(FreezeSeverity.DAMAGING, exact.severity());
        assertTrue(exact.isVisible());
        assertTrue(exact.isFullyFrozen());

        assertEquals(220, over.frozenTicks());
        assertEquals(1.0f, over.progress());
        assertEquals(100, over.percentage());
        assertEquals(0, over.ticksUntilDamage());
        assertEquals(0.0f, over.secondsUntilDamage());
        assertEquals(FreezeSeverity.DAMAGING, over.severity());
        assertTrue(over.isFullyFrozen());
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "-10, 0",
            "0, -140",
            "-5, -20"
    })
    void nonPositiveRequiredTicksWithNoFreezeNeverProduceNaNOrInfinity(int frozen, int required) {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(frozen, required);

        assertTrue(Float.isFinite(snapshot.progress()));
        assertTrue(Float.isFinite(snapshot.secondsUntilDamage()));
        assertEquals(0.0f, snapshot.progress());
        assertEquals(0, snapshot.percentage());
        assertEquals(0.0f, snapshot.secondsUntilDamage());
        assertEquals(FreezeSeverity.NONE, snapshot.severity());
        assertFalse(snapshot.isVisible());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 0",
            "15, -10"
    })
    void nonPositiveRequiredTicksWithPositiveFreezeClampToDamagingSafely(int frozen, int required) {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(frozen, required);

        assertTrue(Float.isFinite(snapshot.progress()));
        assertTrue(Float.isFinite(snapshot.secondsUntilDamage()));
        assertEquals(1.0f, snapshot.progress());
        assertEquals(100, snapshot.percentage());
        assertEquals(0, snapshot.ticksUntilDamage());
        assertEquals(0.0f, snapshot.secondsUntilDamage());
        assertEquals(FreezeSeverity.DAMAGING, snapshot.severity());
        assertTrue(snapshot.isVisible());
        assertTrue(snapshot.isFullyFrozen());
    }

    @Test
    void singleArgumentOverloadUsesVanillaDefaultRequiredTicks() {
        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(140);

        assertEquals(FreezeStateCalculator.DEFAULT_TICKS_REQUIRED_TO_FREEZE, snapshot.requiredTicks());
        assertEquals(FreezeSeverity.DAMAGING, snapshot.severity());
    }

    @Test
    void overlayAlphaScalingCoversZeroDefaultFullOutOfBoundsAndNonFinite() {
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(0.8f, 0.0f));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(0.0f, 0.35f));
        assertEquals(0.35f, FreezeStateCalculator.calculateOverlayAlpha(1.0f, 0.35f), 1e-5f);
        assertEquals(0.175f, FreezeStateCalculator.calculateOverlayAlpha(0.5f, 0.35f), 1e-5f);
        assertEquals(0.75f, FreezeStateCalculator.calculateOverlayAlpha(0.75f, 1.0f), 1e-5f);
        assertEquals(1.0f, FreezeStateCalculator.calculateOverlayAlpha(1.0f, 1.0f), 1e-5f);
        assertEquals(1.0f, FreezeStateCalculator.calculateOverlayAlpha(1.5f, 2.0f));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(-0.2f, 0.5f));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(0.5f, -0.5f));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(Float.NaN, 0.35f));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(0.5f, Float.NaN));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(0.5f, Float.POSITIVE_INFINITY));
        assertEquals(0.0f, FreezeStateCalculator.calculateOverlayAlpha(Float.NEGATIVE_INFINITY, 0.35f));
    }

    @Test
    void activeReflectsPositiveFrozenTicksAcrossAllSeverityBands() {
        assertFalse(FreezeStateCalculator.calculate(-10, 140).active());
        assertFalse(FreezeStateCalculator.calculate(0, 140).active());
        assertTrue(FreezeStateCalculator.calculate(1, 140).active());
        assertTrue(FreezeStateCalculator.calculate(98, 140).active());
        assertTrue(FreezeStateCalculator.calculate(140, 140).active());
        assertTrue(FreezeStateCalculator.calculate(200, 140).active());
    }

    @Test
    void integerTenthsTimerCadenceHoldsExactTwoTickStepsWithoutFloatJitter() {
        assertEquals("0.0", FreezeStateCalculator.calculate(140, 140).formattedSecondsUntilDamage());
        assertEquals("0.1", FreezeStateCalculator.calculate(139, 140).formattedSecondsUntilDamage());
        assertEquals("0.1", FreezeStateCalculator.calculate(138, 140).formattedSecondsUntilDamage());
        assertEquals("0.2", FreezeStateCalculator.calculate(137, 140).formattedSecondsUntilDamage());
        assertEquals("0.2", FreezeStateCalculator.calculate(136, 140).formattedSecondsUntilDamage());
        assertEquals("7.0", FreezeStateCalculator.calculate(1, 140).formattedSecondsUntilDamage());
        assertEquals("7.0", FreezeStateCalculator.calculate(0, 140).formattedSecondsUntilDamage());

        // Verify every 0.1s bucket from 7.0s down to 0.1s lasts an exact 2 ticks across ticksFrozen 1..139
        // (tick 0 is not active; ticks 1..139 correspond to remainingTicks 139..1)
        for (int tenths = 1; tenths <= 69; tenths++) {
            int lowRemaining = tenths * 2 - 1;
            int highRemaining = tenths * 2;
            String expected = (tenths / 10) + "." + (tenths % 10);

            FreezeSnapshot lowSnap = FreezeStateCalculator.calculate(140 - lowRemaining, 140);
            FreezeSnapshot highSnap = FreezeStateCalculator.calculate(140 - highRemaining, 140);
            FreezeSnapshot nextLowerSnap = FreezeStateCalculator.calculate(140 - (lowRemaining - 1), 140);
            FreezeSnapshot nextHigherSnap = FreezeStateCalculator.calculate(140 - (highRemaining + 1), 140);

            assertEquals(expected, lowSnap.formattedSecondsUntilDamage());
            assertEquals(expected, highSnap.formattedSecondsUntilDamage());
            assertEquals(tenths - 1, nextLowerSnap.tenthsUntilDamage());
            assertEquals(tenths + 1, nextHigherSnap.tenthsUntilDamage());
        }
    }

    @Test
    void snapshotConstructorRejectsNullSeverityAndSanitizesNonFiniteInputs() {
        assertThrows(NullPointerException.class, () ->
                new FreezeSnapshot(10, 140, 0.1f, 10, 130, 6.5f, null));

        FreezeSnapshot sanitized = new FreezeSnapshot(-1, -5, Float.NaN, 999, -2, Float.NEGATIVE_INFINITY, FreezeSeverity.NONE);
        assertEquals(0, sanitized.frozenTicks());
        assertEquals(0, sanitized.requiredTicks());
        assertEquals(0.0f, sanitized.progress());
        assertEquals(100, sanitized.percentage());
        assertEquals(0, sanitized.ticksUntilDamage());
        assertEquals(0.0f, sanitized.secondsUntilDamage());
    }
}
