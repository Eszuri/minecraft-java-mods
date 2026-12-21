package com.lieval.xrayspyglass.client.mixin.sodium;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.client.render.XRayBlockScanner;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockRenderer.class, remap = false)
public abstract class SodiumBlockRendererMixin {
    @Inject(method = "bufferQuad", at = @At("HEAD"))
    private void onFullbrightBufferQuad(MutableQuadViewImpl quad, float[] brightness, Material material, CallbackInfo ci) {
        if (!XRaySpyglassClientMod.isFullbrightActive()) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            brightness[i] = 1.0f;
            quad.setLight(i, 0xF000F0);
        }
    }

    @Inject(method = "renderModel", at = @At("HEAD"), cancellable = true)
    private void onRenderModel(BlockStateModel model, BlockState state, BlockPos pos, BlockPos offset, CallbackInfo ci) {
        if (XRaySpyglassClientMod.isClassicXRayActive()) {
            if (!XRayBlockScanner.isTargetBlock(state.getBlock(), pos)) {
                ci.cancel();
            }
        }
    }
}
