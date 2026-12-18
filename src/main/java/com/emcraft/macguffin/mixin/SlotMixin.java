package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Menu clicks, shift-click, drag and hotbar swaps all check {@code Slot.mayPlace} before placing,
 * and vanilla's plain {@code Slot} always allows it. Ender chest slots refuse a MacGuffin here,
 * including one hidden inside a shulker box or bundle. Also stops creative middle-click clone.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(Slot.class)
public abstract class SlotMixin {
	/** The container this slot belongs to, shadowed from the target class. */
	@Shadow
	@Final
	public Container container;

	/**
	 * Refuses to place a MacGuffin (or anything holding one) in an ender chest slot.
	 *
	 * @param stack the stack being placed
	 * @param cir the callback; set to {@code false} to refuse
	 */
	@Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
	private void macguffin$noEnderChestStorage(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if (this.container instanceof PlayerEnderChestContainer && MacGuffinContents.isOrHoldsMacGuffin(stack)) {
			cir.setReturnValue(false);
		}
	}

	/**
	 * Creative middle-click clone must not copy the MacGuffin (or anything holding one).
	 *
	 * @param player the cloning player
	 * @param cir the callback; set to an empty stack to clone nothing
	 */
	@Inject(method = "safeClone", at = @At("HEAD"), cancellable = true)
	private void macguffin$noClone(Player player, CallbackInfoReturnable<ItemStack> cir) {
		if (MacGuffinContents.isOrHoldsMacGuffin(((Slot) (Object) this).getItem())) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
