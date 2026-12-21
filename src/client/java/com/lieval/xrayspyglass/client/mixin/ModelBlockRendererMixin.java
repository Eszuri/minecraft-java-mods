package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.client.render.XRayBlockScanner;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBlockRenderer.class)
public abstract class ModelBlockRendererMixin {
    @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
    private void xraySpyglass_filterModel(BlockQuadOutput output, float x, float y, float z,
                                         BlockAndTintGetter level, BlockPos pos, BlockState state,
                                         BlockStateModel model, long seed, CallbackInfo ci) {
        if (XRaySpyglassClientMod.isClassicXRayActive() && XRaySpyglassConfig.getInstance().showStructures
                && !XRayBlockScanner.isTargetBlock(state.getBlock(), pos)) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private void xraySpyglass_exposeFace(BlockAndTintGetter level, BlockState state, Direction direction,
                                        BlockPos adjacentPos, CallbackInfoReturnable<Boolean> cir) {
        // Vanilla passes the neighbor's position to this helper.
        if (XRaySpyglassClientMod.isClassicXRayActive() && XRaySpyglassConfig.getInstance().showStructures
                && !XRayBlockScanner.isTargetBlock(level.getBlockState(adjacentPos).getBlock(), adjacentPos)) {
            cir.setReturnValue(true);
        }
    }
}
