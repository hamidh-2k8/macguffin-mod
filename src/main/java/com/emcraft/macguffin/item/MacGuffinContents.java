package com.emcraft.macguffin.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

/** Server-side checks on what a bundle holds, used to keep the MacGuffin from being copied indirectly. */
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
		return scan(contents.items(), 0);
	}

	private static boolean scan(Iterable<ItemStackTemplate> items, int depth) {
		if (depth > MAX_DEPTH) {
			return true;
		}
		for (ItemStackTemplate item : items) {
			if (isMacGuffin(item)) {
				return true;
			}
			BundleContents bundle = item.get(DataComponents.BUNDLE_CONTENTS);
			if (bundle != null && scan(bundle.items(), depth + 1)) {
				return true;
			}
			ItemContainerContents container = item.get(DataComponents.CONTAINER);
			if (container != null && scan(container.nonEmptyItems(), depth + 1)) {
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
