package com.lieval.xrayspyglass.client.mixin;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.client.render.XRayBlockScanner;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AltModelBlockRendererImpl.class, remap = false)
public abstract class IndigoBlockRendererMixin {
    @Shadow
    BlockAndTintGetter level;

    @Shadow
    BlockPos pos;

    @Inject(method = "tesselateBlock", at = @At("HEAD"), cancellable = true)
    private void xraySpyglass_filterModel(QuadEmitter emitter, float x, float y, float z,
                                         BlockAndTintGetter level, BlockPos pos, BlockState state,
                                         BlockStateModel model, long seed, CallbackInfo ci) {
        if (XRaySpyglassClientMod.isClassicXRayActive() && XRaySpyglassConfig.getInstance().showStructures
                && !XRayBlockScanner.isTargetBlock(state.getBlock(), pos)) {
            ci.cancel();
        }
    }

    @Inject(method = "shouldCullFace", at = @At("HEAD"), cancellable = true)
    private void xraySpyglass_exposeFace(Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (direction != null && XRaySpyglassClientMod.isClassicXRayActive()
                && XRaySpyglassConfig.getInstance().showStructures) {
            BlockPos adjacentPos = this.pos.relative(direction);
            if (!XRayBlockScanner.isTargetBlock(this.level.getBlockState(adjacentPos).getBlock(), adjacentPos)) {
                cir.setReturnValue(false);
            }
        }
    }
}
