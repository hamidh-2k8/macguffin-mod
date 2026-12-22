package main.java.com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents players from placing the MacGuffin into shulker boxes.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(ShulkerBoxSlot.class)
public abstract class ShulkerBoxSlotMixin {

    @Inject(
        method = "mayPlace",
        at = @At("HEAD"),
        cancellable = true
    )
    private void macguffin$preventInsertion(
            ItemStack stack,
            CallbackInfoReturnable<Boolean> cir) {

        if (MacGuffinContents.isOrHoldsMacGuffin(stack)) {
            cir.setReturnValue(false);
        }
    }
}