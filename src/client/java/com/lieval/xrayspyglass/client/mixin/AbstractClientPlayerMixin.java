package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void onGetFieldOfViewModifier(boolean isFirstPerson, float partialTick, CallbackInfoReturnable<Float> cir) {
        XRaySpyglassConfig config = XRaySpyglassConfig.getInstance();
        if (config.enabled && config.noZoom && ((AbstractClientPlayer) (Object) this).isScoping()) {
            cir.setReturnValue(1.0F);
        }
    }
}
