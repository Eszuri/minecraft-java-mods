package com.lieval.xrayspyglass.client.mixin.sodium;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.client.render.XRayBlockScanner;
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBlockRenderContext.class, remap = false)
public abstract class SodiumAbstractBlockRenderContextMixin {
    @Shadow
    protected BlockState state;

    @Shadow
    protected BlockPos pos;

    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private void onShouldDrawSide(Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (XRaySpyglassClientMod.isClassicXRayActive()) {
            if (this.state != null && XRayBlockScanner.isTargetBlock(this.state.getBlock())) {
                cir.setReturnValue(true);
            }
        }
    }
}
