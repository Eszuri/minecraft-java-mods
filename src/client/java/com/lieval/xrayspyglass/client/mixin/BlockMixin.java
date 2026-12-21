package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.client.render.XRayBlockScanner;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockMixin {
    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void onShouldRenderFace(BlockState state, BlockState adjacentState, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (XRaySpyglassClientMod.isClassicXRayActive()) {
            if (XRayBlockScanner.isTargetBlock(state.getBlock())) {
                cir.setReturnValue(true);
            } else if (!XRaySpyglassConfig.getInstance().showStructures) {
                cir.setReturnValue(false);
            }
        }
    }
}
