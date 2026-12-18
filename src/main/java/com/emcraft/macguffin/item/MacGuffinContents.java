package com.emcraft.macguffin.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

/** Server-side checks for a MacGuffin hidden inside other items, so it can't be copied or stored indirectly. */
public final class MacGuffinContents {
	/** Safety cap on nesting depth; anything deeper is treated as unsafe (fail closed). */
	private static final int MAX_DEPTH = 32;

	private MacGuffinContents() {
	}

	/**
	 * True if any stored item, at any nesting depth, is a MacGuffin or carries a MacGuffin ID
	 * (covers canonical, duplicate and malformed copies).
	 */
	public static boolean containsMacGuffin(BundleContents contents) {
		return anyHolds(contents.items(), 1);
	}

	/**
	 * True if the item is a MacGuffin, or holds one inside a bundle or container
	 * (e.g. a shulker box) at any depth.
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
