package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.MacGuffinContents;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.ItemStackWithSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Backstop for paths that skip menu slots, such as {@code /item replace} on enderchest slots.
 * Loading saved data is exempt so an existing item is never silently dropped. A refused write
 * is ignored without error, so the command that triggered it may still report success.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(PlayerEnderChestContainer.class)
public abstract class PlayerEnderChestContainerMixin extends SimpleContainer {
	@Unique
	private boolean macguffin$loading;

	/** Required by the superclass; never called, mixin constructors are discarded. */
	protected PlayerEnderChestContainerMixin() {
		super(27);
	}

	/**
	 * Marks the container as loading while saved slots are read.
	 *
	 * @param list the saved slots
	 * @param original the wrapped vanilla method
	 */
	@WrapMethod(method = "fromSlots")
	private void macguffin$markLoading(ValueInput.TypedInputList<ItemStackWithSlot> list, Operation<Void> original) {
		this.macguffin$loading = true;

		try {
			original.call(list);
		} finally {
			this.macguffin$loading = false;
		}
	}

	/**
	 * Writes a stack into a slot unless it is, or holds, a MacGuffin (and the container is not loading).
	 *
	 * @param slot the slot index
	 * @param stack the stack to store
	 */
	@Override
	public void setItem(int slot, ItemStack stack) {
		if (!this.macguffin$loading && MacGuffinContents.isOrHoldsMacGuffin(stack)) {
			Macguffin.LOGGER.warn("Refused to put the MacGuffin into an ender chest slot");
			return;
		}
		
		super.setItem(slot, stack);
	}
}
