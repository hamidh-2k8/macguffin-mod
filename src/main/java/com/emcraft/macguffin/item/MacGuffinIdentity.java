package com.emcraft.macguffin.item;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Read-only access to the canonical instance ID stored on the MacGuffin stack.
 * This class never creates an ID; issuing one belongs to the game-state owner.
 * 
 * @author Austin
 * @version 1.0
 */
public final class MacGuffinIdentity {

	/** Key inside the stack's custom_data component. */
	public static final String ID_KEY = "macguffin_id";

	private MacGuffinIdentity() {}

	/** 
	 * Returns the stack's canonical ID, or empty if it is not a MacGuffin or has no valid ID. 
	 * @param stack the item stack to read the ID from
	 * @return the stack's canonical ID, or empty if it is not a MacGuffin or has no valid ID
	 */
	public static Optional<UUID> read(ItemStack stack) {
		if (!stack.is(ModItems.MACGUFFIN)) {
			return Optional.empty();
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return Optional.empty();
		}
		return data.copyTag().read(ID_KEY, net.minecraft.core.UUIDUtil.CODEC);
	}
}
