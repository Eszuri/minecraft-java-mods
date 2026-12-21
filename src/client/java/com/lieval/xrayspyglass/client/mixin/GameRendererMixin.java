package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "nightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void onNightVisionScale(LivingEntity entity, float partialTick, CallbackInfoReturnable<Float> cir) {
        if (XRaySpyglassClientMod.isFullbrightActive()) {
            cir.setReturnValue(1.0F);
        }
    }
}
