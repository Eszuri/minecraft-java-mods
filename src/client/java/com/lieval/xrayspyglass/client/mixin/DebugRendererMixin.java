package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.render.XRayBlockScanner;
import com.lieval.xrayspyglass.client.render.XRayStructureRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public abstract class DebugRendererMixin {
    @Inject(method = "emitGizmos", at = @At("TAIL"))
    private void onEmitGizmos(Frustum frustum, double camX, double camY, double camZ, float partialTick, CallbackInfo ci) {
        XRayBlockScanner.render(frustum);
        XRayStructureRenderer.render(frustum);
    }
}
