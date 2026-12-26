package com.epsilonzerolabs.frostclarity.config;

/**
 * Immutable, self-sanitizing client configuration for Frost Clarity.
 *
 * @param overlayOpacity frost/powder-snow overlay opacity multiplier in {@code [0.0f, 1.0f]}
 * @param hudEnabled     whether the compact freeze HUD indicator is enabled
 * @param hudOffsetX     horizontal HUD offset in GUI pixels, clamped to {@code [-1000, 1000]}
 * @param hudOffsetY     vertical HUD offset in GUI pixels, clamped to {@code [-1000, 1000]}
 */
public record FrostClarityConfig(
        float overlayOpacity,
        boolean hudEnabled,
        int hudOffsetX,
        int hudOffsetY
) {
    public static final float DEFAULT_OVERLAY_OPACITY = 0.35f;
    public static final boolean DEFAULT_HUD_ENABLED = true;
    public static final int DEFAULT_HUD_OFFSET_X = 0;
    public static final int DEFAULT_HUD_OFFSET_Y = 0;

    public static final float MIN_OVERLAY_OPACITY = 0.0f;
    public static final float MAX_OVERLAY_OPACITY = 1.0f;
    public static final int MIN_HUD_OFFSET = -1000;
    public static final int MAX_HUD_OFFSET = 1000;

    private static final FrostClarityConfig DEFAULTS = new FrostClarityConfig(
            DEFAULT_OVERLAY_OPACITY,
            DEFAULT_HUD_ENABLED,
            DEFAULT_HUD_OFFSET_X,
            DEFAULT_HUD_OFFSET_Y
    );

    public FrostClarityConfig {
        overlayOpacity = sanitizeOpacity(overlayOpacity);
        hudOffsetX = sanitizeOffset(hudOffsetX);
        hudOffsetY = sanitizeOffset(hudOffsetY);
    }

    public static FrostClarityConfig defaults() {
        return DEFAULTS;
    }

    public static float sanitizeOpacity(float value) {
        if (!Float.isFinite(value)) {
            return DEFAULT_OVERLAY_OPACITY;
        }
        float clamped = Math.clamp(value, MIN_OVERLAY_OPACITY, MAX_OVERLAY_OPACITY);
        return clamped == 0.0f ? 0.0f : clamped;
    }

    public static int sanitizeOffset(int value) {
        return Math.clamp(value, MIN_HUD_OFFSET, MAX_HUD_OFFSET);
    }

    public int overlayOpacityPercent() {
        return Math.round(overlayOpacity * 100.0f);
    }

    public FrostClarityConfig withOverlayOpacity(float newOpacity) {
        return new FrostClarityConfig(newOpacity, hudEnabled, hudOffsetX, hudOffsetY);
    }

    public FrostClarityConfig withOverlayOpacityPercent(int percent) {
        int clampedPercent = Math.clamp(percent, 0, 100);
        return withOverlayOpacity(clampedPercent / 100.0f);
    }

    public FrostClarityConfig withHudEnabled(boolean enabled) {
        return new FrostClarityConfig(overlayOpacity, enabled, hudOffsetX, hudOffsetY);
    }

    public FrostClarityConfig withHudOffset(int offsetX, int offsetY) {
        return new FrostClarityConfig(overlayOpacity, hudEnabled, offsetX, offsetY);
    }
}
