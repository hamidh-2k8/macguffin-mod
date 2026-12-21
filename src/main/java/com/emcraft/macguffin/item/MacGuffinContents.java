package com.emcraft.macguffin.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

//TODO: Change recursive method to check current item and container

/**
 * Detects a MacGuffin hidden inside other items, so it can't be copied or stored
 * indirectly (for example inside a bundle or shulker box).
 *
 * <p>An item counts as a MacGuffin if it is the MacGuffin item type <em>or</em> carries
 * the {@link MacGuffinIdentity#ID_KEY} marker in its custom data. Nesting is followed through
 * {@code BUNDLE_CONTENTS} and {@code CONTAINER} components up to a fixed depth; anything
 * deeper is treated as a match (fail closed). Pure and side-effect free, safe on either side.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class MacGuffinContents {
	/** Safety cap on nesting depth; anything deeper is treated as unsafe (fail closed). */
	private static final int MAX_DEPTH = 32;

	private MacGuffinContents() {
	}

	/**
	 * Checks whether a bundle's stored items include a MacGuffin at any depth.
	 *
	 * @param contents the bundle contents to inspect
	 * @return {@code true} if any stored item is, or holds, a MacGuffin
	 */
	public static boolean containsMacGuffin(BundleContents contents) {
		return anyHolds(contents.items(), 1);
	}

	/**
	 * Checks whether an item is a MacGuffin or holds one inside a bundle or container
	 * (such as a shulker box) at any depth.
	 *
	 * @param item the item or stack to inspect
	 * @return {@code true} if it is, or holds, a MacGuffin
	 */
	public static boolean isOrHoldsMacGuffin(ItemInstance item) {
		return holds(item, 0);
	}

	private static boolean holds(ItemInstance item, int depth) {
		if (depth > MAX_DEPTH) {
			return true;
		}

		if (isMacGuffin(item)) {
			return true;
		}

		BundleContents bundle = item.get(DataComponents.BUNDLE_CONTENTS);
		if (bundle != null && anyHolds(bundle.items(), depth + 1)) {
			return true;
		}

		ItemContainerContents container = item.get(DataComponents.CONTAINER);
		return container != null && anyHolds(container.nonEmptyItems(), depth + 1);
	}

	private static boolean anyHolds(Iterable<? extends ItemInstance> items, int depth) {
		for (ItemInstance item : items) {
			if (holds(item, depth)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isMacGuffin(ItemInstance item) {
		if (item.is(ModItems.MACGUFFIN)) {
			return true;
		}
		
		CustomData data = item.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().contains(MacGuffinIdentity.ID_KEY);
	}
}
