package com.epsilonzerolabs.frostclarity.mixin;

import com.epsilonzerolabs.frostclarity.FrostClarityClient;
import com.epsilonzerolabs.frostclarity.domain.FreezeStateCalculator;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Non-invasively scales or skips the powder-snow / frost screen overlay in {@link Hud#extractCameraOverlays}.
 */
@Mixin(Hud.class)
public abstract class FrostOverlayMixin {

    @WrapOperation(
            method = "extractCameraOverlays",
            slice = @Slice(
                    from = @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/gui/Hud;POWDER_SNOW_OUTLINE_LOCATION:Lnet/minecraft/resources/Identifier;"
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V",
                    ordinal = 0
            )
    )
    private void frostclarity$applyFrostOverlayOpacity(
            Hud instance,
            GuiGraphicsExtractor graphics,
            Identifier texture,
            float alpha,
            Operation<Void> original
    ) {
        float configuredOpacity = FrostClarityClient.getConfig().overlayOpacity();
        if (configuredOpacity <= 0.0f) {
            return;
        }
        float effectiveAlpha = FreezeStateCalculator.calculateOverlayAlpha(alpha, configuredOpacity);
        if (effectiveAlpha <= 0.0f) {
            return;
        }
        original.call(instance, graphics, texture, effectiveAlpha);
    }
}
