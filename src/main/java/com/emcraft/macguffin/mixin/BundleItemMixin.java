package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops a MacGuffin from being added to a bundle that is already sitting in an ender chest,
 * which would bypass the slot check. Bundles elsewhere are untouched.
 */
@Mixin(BundleItem.class)
public abstract class BundleItemMixin {
	@Inject(method = "overrideOtherStackedOnMe", at = @At("HEAD"), cancellable = true)
	private void macguffin$noInsertIntoEnderChestBundle(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction,
			Player player, SlotAccess carriedItem, CallbackInfoReturnable<Boolean> cir) {
		if (slot.container instanceof PlayerEnderChestContainer && MacGuffinContents.isOrHoldsMacGuffin(other)) {
			cir.setReturnValue(true); // click consumed, nothing changes
		}
	}
}
