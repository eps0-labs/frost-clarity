package com.epsilonzerolabs.frostclarity.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrostClarityConfigManagerTest {

    @Test
    void configConstructorSanitizesNonFiniteAndOutOfRangeValues() {
        FrostClarityConfig nanConfig = new FrostClarityConfig(Float.NaN, true, -5000, 5000);
        assertEquals(FrostClarityConfig.DEFAULT_OVERLAY_OPACITY, nanConfig.overlayOpacity());
        assertEquals(FrostClarityConfig.MIN_HUD_OFFSET, nanConfig.hudOffsetX());
        assertEquals(FrostClarityConfig.MAX_HUD_OFFSET, nanConfig.hudOffsetY());

        FrostClarityConfig infConfig = new FrostClarityConfig(Float.POSITIVE_INFINITY, false, 10, -10);
        assertEquals(FrostClarityConfig.DEFAULT_OVERLAY_OPACITY, infConfig.overlayOpacity());
        assertFalse(infConfig.hudEnabled());

        FrostClarityConfig negInfConfig = new FrostClarityConfig(Float.NEGATIVE_INFINITY, true, 0, 0);
        assertEquals(FrostClarityConfig.DEFAULT_OVERLAY_OPACITY, negInfConfig.overlayOpacity());

        FrostClarityConfig clampedLow = new FrostClarityConfig(-0.25f, true, 0, 0);
        assertEquals(0.0f, clampedLow.overlayOpacity());

        FrostClarityConfig clampedHigh = new FrostClarityConfig(2.5f, true, 0, 0);
        assertEquals(1.0f, clampedHigh.overlayOpacity());

        FrostClarityConfig percentClamped = FrostClarityConfig.defaults().withOverlayOpacityPercent(150);
        assertEquals(1.0f, percentClamped.overlayOpacity());
        assertEquals(100, percentClamped.overlayOpacityPercent());
    }

    @Test
    void loadCreatesParentDirectoriesAndDefaultFileWhenMissing(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("nested/config/frostclarity.json");
        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);

        FrostClarityConfig loaded = manager.load();

        assertEquals(FrostClarityConfig.defaults(), loaded);
        assertTrue(Files.exists(configPath));
    }

    @Test
    void partialJsonPreservesDefaultsForOmittedFields(@TempDir Path tempDir) throws IOException {
        Path configPath = tempDir.resolve("frostclarity.json");
        Files.writeString(configPath, "{\"overlayOpacity\": 0.5}", StandardCharsets.UTF_8);

        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);
        FrostClarityConfig loaded = manager.load();

        assertEquals(0.5f, loaded.overlayOpacity(), 1e-5f);
        assertTrue(loaded.hudEnabled(), "Omitted hudEnabled must remain true");
        assertEquals(0, loaded.hudOffsetX());
        assertEquals(0, loaded.hudOffsetY());
    }

    @Test
    void partialJsonOmittingOverlayOpacityPreservesDefaultOpacity(@TempDir Path tempDir) throws IOException {
        Path configPath = tempDir.resolve("frostclarity.json");
        Files.writeString(configPath, "{\"hudEnabled\": false, \"hudOffsetY\": -24}", StandardCharsets.UTF_8);

        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);
        FrostClarityConfig loaded = manager.load();

        assertEquals(FrostClarityConfig.DEFAULT_OVERLAY_OPACITY, loaded.overlayOpacity(), 1e-5f);
        assertFalse(loaded.hudEnabled());
        assertEquals(0, loaded.hudOffsetX());
        assertEquals(-24, loaded.hudOffsetY());
    }

    @Test
    void explicitNullAndEmptyObjectPreserveDefaults(@TempDir Path tempDir) throws IOException {
        Path configPath = tempDir.resolve("frostclarity.json");
        Files.writeString(
                configPath,
                "{\"overlayOpacity\": null, \"hudEnabled\": null, \"hudOffsetX\": null, \"hudOffsetY\": null}",
                StandardCharsets.UTF_8
        );

        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);
        assertEquals(FrostClarityConfig.defaults(), manager.load());

        Files.writeString(configPath, "{}", StandardCharsets.UTF_8);
        assertEquals(FrostClarityConfig.defaults(), manager.load());
    }

    @Test
    void loadClampsOutOfRangeValuesAndRejectsOverflowedFloat(@TempDir Path tempDir) throws IOException {
        Path configPath = tempDir.resolve("frostclarity.json");
        Files.writeString(
                configPath,
                "{\"overlayOpacity\": -0.75, \"hudEnabled\": true, \"hudOffsetX\": -2500, \"hudOffsetY\": 9999}",
                StandardCharsets.UTF_8
        );

        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);
        FrostClarityConfig clampedLow = manager.load();
        assertEquals(0.0f, clampedLow.overlayOpacity());
        assertEquals(-1000, clampedLow.hudOffsetX());
        assertEquals(1000, clampedLow.hudOffsetY());

        Files.writeString(configPath, "{\"overlayOpacity\": 1e50}", StandardCharsets.UTF_8);
        FrostClarityConfig nonFiniteFallback = manager.load();
        assertEquals(FrostClarityConfig.DEFAULT_OVERLAY_OPACITY, nonFiniteFallback.overlayOpacity());
        assertTrue(nonFiniteFallback.hudEnabled());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{broken json",
            "",
            "   ",
            "null",
            "[1, 2, 3]",
            "{\"hudOffsetX\": \"not-a-number\"}"
    })
    void malformedOrEmptyJsonFallsBackToDefaultsWithoutCrashing(String badJson, @TempDir Path tempDir) throws IOException {
        Path configPath = tempDir.resolve("frostclarity.json");
        Files.writeString(configPath, badJson, StandardCharsets.UTF_8);

        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);
        FrostClarityConfig loaded = manager.load();

        assertEquals(FrostClarityConfig.defaults(), loaded);
        assertEquals(badJson, Files.readString(configPath, StandardCharsets.UTF_8));
    }

    @Test
    void saveAndReloadRoundTripCreatesParentDirectoriesAndPreservesValues(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("deep/sub/frostclarity.json");
        FrostClarityConfigManager writer = new FrostClarityConfigManager(configPath);
        FrostClarityConfig custom = new FrostClarityConfig(0.62f, false, 48, -32);

        assertTrue(writer.save(custom));
        assertTrue(Files.exists(configPath));

        FrostClarityConfigManager reader = new FrostClarityConfigManager(configPath);
        FrostClarityConfig reloaded = reader.load();

        assertEquals(custom, reloaded);
        assertEquals(custom, reader.getConfig());
    }

    @Test
    void resetRestoresDefaultsAndPersistsToDisk(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("frostclarity.json");
        FrostClarityConfigManager manager = new FrostClarityConfigManager(configPath);
        manager.save(new FrostClarityConfig(0.0f, false, 120, -80));

        FrostClarityConfig reset = manager.reset();

        assertEquals(FrostClarityConfig.defaults(), reset);
        assertEquals(FrostClarityConfig.defaults(), new FrostClarityConfigManager(configPath).load());
    }
}
