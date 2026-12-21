package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftGlowingMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void onShouldEntityAppearGlowing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (XRaySpyglassClientMod.isGlowingActive()) {
            Minecraft mc = Minecraft.getInstance();
            if (entity != mc.player) {
                cir.setReturnValue(true);
            }
        }
    }
}
