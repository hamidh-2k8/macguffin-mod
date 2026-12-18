package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** /clear skips the MacGuffin, and any item holding one, so it can't be deleted that way. */
@Mixin(Inventory.class)
public abstract class InventoryMixin {
	@ModifyVariable(method = "clearOrCountMatchingItems", at = @At("HEAD"), argsOnly = true)
	private Predicate<ItemStack> macguffin$skipMacGuffin(Predicate<ItemStack> predicate) {
		return predicate.and(stack -> !MacGuffinContents.isOrHoldsMacGuffin(stack));
	}
}
