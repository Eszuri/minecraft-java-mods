package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OptionInstance.class)
public abstract class OptionInstanceMixin {
    // Shaderpacks (e.g. Complementary via Iris screenBrightness) treat gamma > 1.0 as a fullbright mod signal.
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void xRaySpyglass_fullbrightGamma(CallbackInfoReturnable<Object> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        Options options = mc.options;
        if (options == null || (Object) this != options.gamma()) {
            return;
        }
        if (XRaySpyglassClientMod.optionsSavingThread == Thread.currentThread()) {
            return;
        }
        if (XRaySpyglassClientMod.isFullbrightActive()) {
            cir.setReturnValue(2.0D);
        }
    }
}
