package main.java.com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents the MacGuffin from being stored inside bundles.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(BundleContents.class)
public abstract class BundleContentsMixin {

    @Inject(
        method = "canItemBeInBundle",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void macguffin$preventInsertion(
            ItemStack stack,
            CallbackInfoReturnable<Boolean> cir) {

        if (MacGuffinContents.isOrHoldsMacGuffin(stack)) {
            cir.setReturnValue(false);
        }
    }
}