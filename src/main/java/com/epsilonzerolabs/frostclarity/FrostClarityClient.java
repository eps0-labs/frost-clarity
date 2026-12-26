package com.epsilonzerolabs.frostclarity;

import com.epsilonzerolabs.frostclarity.command.FrostClarityCommands;
import com.epsilonzerolabs.frostclarity.config.FrostClarityConfig;
import com.epsilonzerolabs.frostclarity.config.FrostClarityConfigManager;
import com.epsilonzerolabs.frostclarity.hud.FreezeHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class FrostClarityClient implements ClientModInitializer {
    public static final String MOD_ID = "frostclarity";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static FrostClarityConfigManager configManager;

    @Override
    public void onInitializeClient() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json");
        configManager = new FrostClarityConfigManager(configPath);
        FrostClarityConfig loaded = configManager.load();

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                FreezeHudRenderer.ELEMENT_ID,
                new FreezeHudRenderer()
        );
        FrostClarityCommands.register();

        LOGGER.info(
                "Initialized Frost Clarity (opacity={}%, hudEnabled={})",
                loaded.overlayOpacityPercent(),
                loaded.hudEnabled()
        );
    }

    public static FrostClarityConfig getConfig() {
        return configManager != null ? configManager.getConfig() : FrostClarityConfig.defaults();
    }

    public static FrostClarityConfigManager getConfigManager() {
        if (configManager == null) {
            throw new IllegalStateException("FrostClarityClient has not been initialized yet");
        }
        return configManager;
    }
}
