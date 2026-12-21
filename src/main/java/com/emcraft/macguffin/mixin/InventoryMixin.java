package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Makes {@code /clear} skip the MacGuffin, and any item holding one, so it can't be deleted
 * that way.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {
	
	/**
	 * Narrows the clear/count predicate.
	 *
	 * @param predicate the command's original predicate
	 * @return the predicate, additionally requiring that the stack is not, and does not hold, a MacGuffin
	 */
	@ModifyVariable(method = "clearOrCountMatchingItems", at = @At("HEAD"), argsOnly = true)
	private Predicate<ItemStack> macguffin$skipMacGuffin(Predicate<ItemStack> predicate) {
		return predicate.and(stack -> !MacGuffinContents.isOrHoldsMacGuffin(stack));
	}
}
