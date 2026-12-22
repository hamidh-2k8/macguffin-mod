package com.emcraft.macguffin.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.Holder;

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
	 * Creates a duplicate of the MacGuffin's contents,
	 * applying the Maritouch easter egg when appropriate.
	 *
	 * @param contents the contents to duplicate
	 * @param level the server level
	 * @return the duplicated item or bundle
	 */
	public static ItemStack createCopy(
			BundleContents contents, ServerLevel level) {

		List<ItemStackTemplate> copiedItems = new ArrayList<>();

		for (ItemStackTemplate template : contents.items()) {

			Component name = template.get(DataComponents.CUSTOM_NAME);

			if (template.is(Items.COD)
					&& name != null
					&& name.getString().equals("Maritouch")) {

				ItemStack cod = template.create();

				Holder<Enchantment> knockback = level.registryAccess()
						.lookupOrThrow(Registries.ENCHANTMENT)
						.getOrThrow(Enchantments.KNOCKBACK);

				cod.enchant(knockback, 255);

				// Return the fish directly if it is the only item.
				if (contents.size() == 1 && cod.getCount() == 1) {
					return cod;
				}

				copiedItems.add(
						ItemStackTemplate.fromNonEmptyStack(cod)
				);

			} else {
				copiedItems.add(template);
			}
		}

		ItemStack copy = new ItemStack(Items.BUNDLE);

		copy.set(
				DataComponents.BUNDLE_CONTENTS,
				new BundleContents(List.copyOf(copiedItems))
		);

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
