package com.emcraft.macguffin.item;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Access to the identifiers stored on a MacGuffin stack's {@code custom_data} component.
 *
 * <p>The instance ID is read-only here and is never created by this mod. The last-holder UUID is
 * maintained by {@link MacGuffinItem} so a destroyed MacGuffin can be returned to its holder.
 * Both are stored as UUIDs in vanilla's standard encoding. The instance-ID encoding has not been
 * confirmed against the partner's issuance code.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class MacGuffinIdentity {
	/** Key inside the stack's {@code custom_data} component that marks a MacGuffin instance. */
	public static final String ID_KEY = "macguffin_id";

	/** Key inside {@code custom_data} holding the UUID of the player who last held the item. */
	public static final String LAST_HOLDER_KEY = "macguffin_last_holder";

	private MacGuffinIdentity() {}

	/**
	 * Reads the canonical instance ID from a stack.
	 *
	 * @param stack the stack to inspect
	 * @return the ID, or empty if the stack is not a MacGuffin or has no valid ID
	 */
	public static Optional<UUID> read(ItemStack stack) {
		return readKey(stack, ID_KEY);
	}

	/**
	 * Reads the UUID of the player who last held the stack in their inventory.
	 *
	 * @param stack the stack to inspect
	 * @return the holder, or empty if the stack is not a MacGuffin or no holder was recorded
	 */
	public static Optional<UUID> readLastHolder(ItemStack stack) {
		return readKey(stack, LAST_HOLDER_KEY);
	}

	/**
	 * Records the player who is now holding the stack, replacing any earlier value.
	 *
	 * @param stack the MacGuffin stack to update
	 * @param holder the player's UUID
	 */
	public static void writeLastHolder(ItemStack stack, UUID holder) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.store(LAST_HOLDER_KEY, UUIDUtil.CODEC, holder));
	}

	private static Optional<UUID> readKey(ItemStack stack, String key) {
		if (!stack.is(ModItems.MACGUFFIN)) {
			return Optional.empty();
		}
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return Optional.empty();
		}
		return data.copyTag().read(key, UUIDUtil.CODEC);
	}
}
