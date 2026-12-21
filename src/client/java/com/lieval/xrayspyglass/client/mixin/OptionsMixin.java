package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = "save", at = @At("HEAD"))
    private void xRaySpyglass_beginSave(CallbackInfo ci) {
        XRaySpyglassClientMod.optionsSavingThread = Thread.currentThread();
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void xRaySpyglass_endSave(CallbackInfo ci) {
        XRaySpyglassClientMod.optionsSavingThread = null;
    }
}
