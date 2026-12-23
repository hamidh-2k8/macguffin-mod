package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents hoppers and droppers from inserting the MacGuffin into a decorated pot.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Inject(method = "canPlaceItemInContainer", at = @At("HEAD"), cancellable = true)
    private static void macguffin$preventPotInsertion(
            Container container,
            ItemStack stack,
            int slot,
            @Nullable Direction direction,
            CallbackInfoReturnable<Boolean> cir) {

        if (container instanceof DecoratedPotBlockEntity && MacGuffinContents.isOrHoldsMacGuffin(stack)) {
            cir.setReturnValue(false);
        }
    }
}
