package com.shpakvisuals.mixin;

import com.shpakvisuals.effects.SkyAtmosphereEffects;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hooks the actual Minecraft background/fog pipeline. */
@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private static void shpak$gradeFogColour(Camera camera, float tickDelta, ClientWorld world,
                                              int viewDistance, float skyDarkness,
                                              CallbackInfoReturnable<Vector4f> cir) {
        cir.setReturnValue(SkyAtmosphereEffects.gradeFogColor(cir.getReturnValue(), world));
    }

    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void shpak$tuneTerrainFog(Camera camera, BackgroundRenderer.FogType fogType,
                                              Vector4f color, float viewDistance, boolean thickFog,
                                              float tickDelta, CallbackInfoReturnable<Fog> cir) {
        cir.setReturnValue(SkyAtmosphereEffects.adjustTerrainFog(cir.getReturnValue(), fogType));
    }
}
