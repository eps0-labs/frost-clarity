package com.epsilonzerolabs.frostclarity.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Loads, validates, and persists {@link FrostClarityConfig} to a JSON file using bundled Gson.
 *
 * <p>Accepts an arbitrary {@link Path} so unit tests can exercise persistence against temporary
 * directories without bootstrapping Fabric Loader.</p>
 */
public final class FrostClarityConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("frostclarity");
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    private final Path configPath;
    private volatile FrostClarityConfig currentConfig = FrostClarityConfig.defaults();

    public FrostClarityConfigManager(Path configPath) {
        this.configPath = Objects.requireNonNull(configPath, "configPath must not be null");
    }

    public Path getConfigPath() {
        return configPath;
    }

    public FrostClarityConfig getConfig() {
        return currentConfig;
    }

    /**
     * Loads configuration from {@link #configPath}.
     *
     * <p>If the file does not exist yet, writes defaults to disk. If the file is missing fields,
     * omitted fields retain their defaults. If the file is corrupted or unreadable, falls back to
     * defaults without crashing or overwriting the user's broken file.</p>
     */
    public FrostClarityConfig load() {
        if (Files.notExists(configPath)) {
            FrostClarityConfig defaults = FrostClarityConfig.defaults();
            currentConfig = defaults;
            save(defaults);
            return defaults;
        }

        try {
            String rawJson = Files.readString(configPath, StandardCharsets.UTF_8);
            RawConfig raw = GSON.fromJson(rawJson, RawConfig.class);
            if (raw == null) {
                LOGGER.warn("Config file at {} was empty or null; using defaults.", configPath);
                currentConfig = FrostClarityConfig.defaults();
                return currentConfig;
            }
            currentConfig = raw.toSanitizedConfig();
            return currentConfig;
        } catch (JsonParseException | IOException e) {
            LOGGER.warn("Failed to read Frost Clarity config at {}; falling back to defaults.", configPath, e);
            currentConfig = FrostClarityConfig.defaults();
            return currentConfig;
        }
    }

    /**
     * Updates the active in-memory configuration and writes it to {@link #configPath},
     * creating parent directories automatically if they do not exist.
     *
     * @return {@code true} if the file was written successfully, {@code false} if an I/O error occurred
     */
    public boolean save(FrostClarityConfig config) {
        Objects.requireNonNull(config, "config must not be null");
        currentConfig = config;

        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            String json = GSON.toJson(RawConfig.from(config)) + System.lineSeparator();
            Files.writeString(configPath, json, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            LOGGER.error("Failed to save Frost Clarity config to {}.", configPath, e);
            return false;
        }
    }

    /**
     * Resets configuration to defaults and persists the reset values to disk.
     */
    public FrostClarityConfig reset() {
        FrostClarityConfig defaults = FrostClarityConfig.defaults();
        save(defaults);
        return defaults;
    }

    /**
     * Boxed Gson transfer object so omitted or explicit-null fields remain {@code null}
     * and cleanly fall back to {@link FrostClarityConfig} defaults instead of Java zero values.
     */
    private static final class RawConfig {
        Float overlayOpacity;
        Boolean hudEnabled;
        Integer hudOffsetX;
        Integer hudOffsetY;

        private static RawConfig from(FrostClarityConfig config) {
            RawConfig raw = new RawConfig();
            raw.overlayOpacity = config.overlayOpacity();
            raw.hudEnabled = config.hudEnabled();
            raw.hudOffsetX = config.hudOffsetX();
            raw.hudOffsetY = config.hudOffsetY();
            return raw;
        }

        private FrostClarityConfig toSanitizedConfig() {
            float opacity = overlayOpacity != null
                    ? overlayOpacity
                    : FrostClarityConfig.DEFAULT_OVERLAY_OPACITY;
            boolean enabled = hudEnabled != null
                    ? hudEnabled
                    : FrostClarityConfig.DEFAULT_HUD_ENABLED;
            int offsetX = hudOffsetX != null
                    ? hudOffsetX
                    : FrostClarityConfig.DEFAULT_HUD_OFFSET_X;
            int offsetY = hudOffsetY != null
                    ? hudOffsetY
                    : FrostClarityConfig.DEFAULT_HUD_OFFSET_Y;
            return new FrostClarityConfig(opacity, enabled, offsetX, offsetY);
        }
    }
}
