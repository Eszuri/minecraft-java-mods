package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void onExtract(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        if (XRaySpyglassClientMod.isFullbrightActive()) {
            state.nightVisionEffectIntensity = 1.0f;
            state.brightness = 1.0f;
            state.darknessEffectScale = 0.0f;
            if (state.nightVisionColor == null) {
                state.nightVisionColor = LightmapRenderStateExtractor.WHITE;
            }
        }
    }
}
