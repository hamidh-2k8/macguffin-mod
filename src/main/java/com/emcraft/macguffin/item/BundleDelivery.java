package com.emcraft.macguffin.item;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;

/**
 * Builds the duplicate bundle and puts stacks into a player's hands. Server-side only.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class BundleDelivery {
	private BundleDelivery() {
	}

	/**
	 * Builds a fresh ordinary bundle holding a copy of the given contents. Only the contents are
	 * copied, never the MacGuffin type, its ID or any other component.
	 *
	 * @param contents the contents to copy
	 * @return a new vanilla bundle stack
	 */
	public static ItemStack createCopy(BundleContents contents) {
		// ItemStackTemplate entries are immutable, so sharing them is safe.
		ItemStack copy = new ItemStack(Items.BUNDLE);
		copy.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.copyOf(contents.items())));
		return copy;
	}

	/**
	 * Gives a stack to a player: inserted if a main-inventory slot is free, otherwise dropped at
	 * their feet. Meant for single-item stacks, so it is never both.
	 *
	 * @param player the receiving player
	 * @param stack the stack to give; consumed on success
	 * @return {@code true} if the stack was inserted or dropped; {@code false} only if the drop
	 *         produced no item entity
	 */
	public static boolean give(ServerPlayer player, ItemStack stack) {
		// Checked explicitly: Inventory.add silently discards the item for a full creative inventory.
		if (player.getInventory().getFreeSlot() >= 0) {
			return player.getInventory().add(stack);
		}
		return player.drop(stack, false, Prediction.SERVER_ONLY) != null;
	}
}
