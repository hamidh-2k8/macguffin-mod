package main.java.com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents automated insertion of the MacGuffin into shulker boxes.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ShulkerBoxBlockEntityMixin {

    @Inject(
        method = "canPlaceItemThroughFace",
        at = @At("HEAD"),
        cancellable = true
    )
    private void macguffin$preventInsertion(
            int slot,
            ItemStack stack,
            @Nullable Direction direction,
            CallbackInfoReturnable<Boolean> cir) {

        if (MacGuffinContents.isOrHoldsMacGuffin(stack)) {
            cir.setReturnValue(false);
        }
    }
}
