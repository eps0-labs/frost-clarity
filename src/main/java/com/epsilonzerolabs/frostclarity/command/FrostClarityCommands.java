package com.epsilonzerolabs.frostclarity.command;

import com.epsilonzerolabs.frostclarity.FrostClarityClient;
import com.epsilonzerolabs.frostclarity.config.FrostClarityConfig;
import com.epsilonzerolabs.frostclarity.config.FrostClarityConfigManager;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/**
 * Registers the client-side {@code /frostclarity} Brigadier command tree.
 */
public final class FrostClarityCommands {

    private FrostClarityCommands() {
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("frostclarity")
                        .executes(context -> showStatus(context.getSource()))
                        .then(ClientCommands.literal("opacity")
                                .then(ClientCommands.argument("percent", IntegerArgumentType.integer(0, 100))
                                        .executes(context -> setOpacity(
                                                context.getSource(),
                                                IntegerArgumentType.getInteger(context, "percent")
                                        ))))
                        .then(ClientCommands.literal("hud")
                                .then(ClientCommands.literal("on")
                                        .executes(context -> setHudEnabled(context.getSource(), true)))
                                .then(ClientCommands.literal("off")
                                        .executes(context -> setHudEnabled(context.getSource(), false))))
                        .then(ClientCommands.literal("reload")
                                .executes(context -> reloadConfig(context.getSource())))
                        .then(ClientCommands.literal("reset")
                                .executes(context -> resetConfig(context.getSource()))))
        );
    }

    private static int showStatus(FabricClientCommandSource source) {
        FrostClarityConfig config = FrostClarityClient.getConfig();
        source.sendFeedback(Component.translatable(
                "frostclarity.command.status",
                config.overlayOpacityPercent(),
                hudStateComponent(config.hudEnabled()),
                config.hudOffsetX(),
                config.hudOffsetY()
        ));
        return Command.SINGLE_SUCCESS;
    }

    private static int setOpacity(FabricClientCommandSource source, int percent) {
        FrostClarityConfigManager manager = FrostClarityClient.getConfigManager();
        FrostClarityConfig updated = manager.getConfig().withOverlayOpacityPercent(percent);
        boolean saved = manager.save(updated);

        source.sendFeedback(Component.translatable(
                "frostclarity.command.opacity.set",
                updated.overlayOpacityPercent()
        ));
        warnIfSaveFailed(source, saved);
        return Command.SINGLE_SUCCESS;
    }

    private static int setHudEnabled(FabricClientCommandSource source, boolean enabled) {
        FrostClarityConfigManager manager = FrostClarityClient.getConfigManager();
        FrostClarityConfig updated = manager.getConfig().withHudEnabled(enabled);
        boolean saved = manager.save(updated);

        String translationKey = enabled
                ? "frostclarity.command.hud.enabled"
                : "frostclarity.command.hud.disabled";
        source.sendFeedback(Component.translatable(translationKey));
        warnIfSaveFailed(source, saved);
        return Command.SINGLE_SUCCESS;
    }

    private static int reloadConfig(FabricClientCommandSource source) {
        FrostClarityConfig reloaded = FrostClarityClient.getConfigManager().load();
        source.sendFeedback(Component.translatable(
                "frostclarity.command.reload.success",
                reloaded.overlayOpacityPercent(),
                hudStateComponent(reloaded.hudEnabled())
        ));
        return Command.SINGLE_SUCCESS;
    }

    private static int resetConfig(FabricClientCommandSource source) {
        FrostClarityConfigManager manager = FrostClarityClient.getConfigManager();
        FrostClarityConfig defaults = FrostClarityConfig.defaults();
        boolean saved = manager.save(defaults);

        source.sendFeedback(Component.translatable(
                "frostclarity.command.reset.success",
                defaults.overlayOpacityPercent(),
                hudStateComponent(defaults.hudEnabled())
        ));
        warnIfSaveFailed(source, saved);
        return Command.SINGLE_SUCCESS;
    }

    private static void warnIfSaveFailed(FabricClientCommandSource source, boolean saved) {
        if (!saved) {
            source.sendError(Component.translatable("frostclarity.command.save.warning"));
        }
    }

    private static Component hudStateComponent(boolean enabled) {
        return Component.translatable(enabled ? "frostclarity.command.state.on" : "frostclarity.command.state.off");
    }
}
