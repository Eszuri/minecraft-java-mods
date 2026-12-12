package com.lieval.stackables.mixin;

import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockTransformer.class)
public abstract class BlockTransformerMixin {
    @Redirect(
        method = "transformBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isStackable()Z"
        )
    )
    private boolean stackable_preventToolConsumption(ItemStack stack) {
        if (stack.has(DataComponents.MAX_DAMAGE)) {
            return false;
        }
        return stack.isStackable();
    }
}
