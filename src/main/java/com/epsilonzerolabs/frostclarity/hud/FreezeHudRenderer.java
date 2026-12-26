package com.epsilonzerolabs.frostclarity.hud;

import com.epsilonzerolabs.frostclarity.FrostClarityClient;
import com.epsilonzerolabs.frostclarity.config.FrostClarityConfig;
import com.epsilonzerolabs.frostclarity.domain.FreezeSeverity;
import com.epsilonzerolabs.frostclarity.domain.FreezeSnapshot;
import com.epsilonzerolabs.frostclarity.domain.FreezeStateCalculator;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Renders the compact client-side freeze progress HUD indicator above the vanilla
 * hotbar/status/actionbar area whenever the player has active frozen ticks.
 */
public final class FreezeHudRenderer implements HudElement {
    public static final Identifier ELEMENT_ID =
            Identifier.fromNamespaceAndPath(FrostClarityClient.MOD_ID, "freeze_indicator");

    private static final int MIN_BAR_WIDTH = 108;
    private static final int PADDING_X = 5;
    private static final int TEXT_GAP = 8;
    private static final int PANEL_HEIGHT = 22;
    private static final int TEXT_OFFSET_Y = 4;
    private static final int BAR_OFFSET_Y = 15;
    private static final int BAR_HEIGHT = 4;
    private static final int BASE_BOTTOM_MARGIN = 74;
    private static final int SCREEN_MARGIN = 2;

    private static final int BACKDROP_COLOR = 0xB80E1621;
    private static final int TRACK_COLOR = 0xFF1A2433;
    private static final int PRIMARY_TEXT_COLOR = 0xFFE8F4FF;

    private static final int CHILLING_FILL_COLOR = 0xFF67D5FF;
    private static final int CHILLING_BORDER_COLOR = 0xFF3E8CB5;
    private static final int CHILLING_ACCENT_COLOR = 0xFFB8ECFF;

    private static final int CRITICAL_FILL_COLOR = 0xFFFFB74D;
    private static final int CRITICAL_BORDER_COLOR = 0xFFD9822B;
    private static final int CRITICAL_ACCENT_COLOR = 0xFFFFD580;

    private static final int DAMAGING_FILL_COLOR = 0xFFFF5252;
    private static final int DAMAGING_BORDER_COLOR = 0xFFD32F2F;
    private static final int DAMAGING_ACCENT_COLOR = 0xFFFF6E6E;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || player.isSpectator()) {
            return;
        }
        if (client.gui == null || client.gui.hud.isHidden()) {
            return;
        }

        FrostClarityConfig config = FrostClarityClient.getConfig();
        if (!config.hudEnabled()) {
            return;
        }

        FreezeSnapshot snapshot = FreezeStateCalculator.calculate(
                player.getTicksFrozen(),
                player.getTicksRequiredToFreeze()
        );
        if (!snapshot.active()) {
            return;
        }

        Font font = client.font;
        Component leftText = Component.translatable("frostclarity.hud.percent", snapshot.percentage());
        Component rightText = snapshot.isFullyFrozen()
                ? Component.translatable("frostclarity.hud.damaging")
                : Component.translatable(
                        "frostclarity.hud.time_to_damage",
                        snapshot.formattedSecondsUntilDamage()
                );

        int leftWidth = font.width(leftText);
        int rightWidth = font.width(rightText);
        int barWidth = Math.max(MIN_BAR_WIDTH, leftWidth + TEXT_GAP + rightWidth);
        int panelWidth = barWidth + PADDING_X * 2;

        int rawX = (graphics.guiWidth() - panelWidth) / 2 + config.hudOffsetX();
        int rawY = graphics.guiHeight() - BASE_BOTTOM_MARGIN - PANEL_HEIGHT + config.hudOffsetY();
        int maxX = Math.max(SCREEN_MARGIN, graphics.guiWidth() - panelWidth - SCREEN_MARGIN);
        int maxY = Math.max(SCREEN_MARGIN, graphics.guiHeight() - PANEL_HEIGHT - SCREEN_MARGIN);
        int x = Math.clamp(rawX, SCREEN_MARGIN, maxX);
        int y = Math.clamp(rawY, SCREEN_MARGIN, maxY);

        int fillColor = fillColorFor(snapshot.severity());
        int borderColor = borderColorFor(snapshot.severity());
        int accentColor = accentColorFor(snapshot.severity());

        graphics.fill(x, y, x + panelWidth, y + PANEL_HEIGHT, BACKDROP_COLOR);
        graphics.outline(x, y, panelWidth, PANEL_HEIGHT, borderColor);

        int textY = y + TEXT_OFFSET_Y;
        graphics.text(font, leftText, x + PADDING_X, textY, PRIMARY_TEXT_COLOR);
        graphics.text(font, rightText, x + panelWidth - PADDING_X - rightWidth, textY, accentColor);

        int barX = x + PADDING_X;
        int barY = y + BAR_OFFSET_Y;
        graphics.fill(barX, barY, barX + barWidth, barY + BAR_HEIGHT, TRACK_COLOR);

        int filledWidth = Math.clamp(Math.round(barWidth * snapshot.progress()), 1, barWidth);
        graphics.fill(barX, barY, barX + filledWidth, barY + BAR_HEIGHT, fillColor);
    }

    private static int fillColorFor(FreezeSeverity severity) {
        return switch (severity) {
            case DAMAGING -> DAMAGING_FILL_COLOR;
            case CRITICAL -> CRITICAL_FILL_COLOR;
            case CHILLING, NONE -> CHILLING_FILL_COLOR;
        };
    }

    private static int borderColorFor(FreezeSeverity severity) {
        return switch (severity) {
            case DAMAGING -> DAMAGING_BORDER_COLOR;
            case CRITICAL -> CRITICAL_BORDER_COLOR;
            case CHILLING, NONE -> CHILLING_BORDER_COLOR;
        };
    }

    private static int accentColorFor(FreezeSeverity severity) {
        return switch (severity) {
            case DAMAGING -> DAMAGING_ACCENT_COLOR;
            case CRITICAL -> CRITICAL_ACCENT_COLOR;
            case CHILLING, NONE -> CHILLING_ACCENT_COLOR;
        };
    }
}
