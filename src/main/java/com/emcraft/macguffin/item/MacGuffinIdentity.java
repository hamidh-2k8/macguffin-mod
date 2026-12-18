package com.emcraft.macguffin.item;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Read-only access to the canonical instance ID stored on a MacGuffin stack.
 *
 * <p>This class never creates or changes an ID; issuing one belongs to the game-state owner.
 * The ID is read as a UUID in vanilla's standard encoding from the {@code custom_data}
 * component. Nothing in this mod calls {@link #read(ItemStack)} yet, and the encoding has not
 * been confirmed against the partner's issuance code.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class MacGuffinIdentity {
	/** Key inside the stack's {@code custom_data} component that marks a MacGuffin instance. */
	public static final String ID_KEY = "macguffin_id";

	private MacGuffinIdentity() {}

	/**
	 * Reads the canonical instance ID from a stack.
	 *
	 * @param stack the stack to inspect
	 * @return the ID, or empty if the stack is not a MacGuffin or has no valid ID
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
