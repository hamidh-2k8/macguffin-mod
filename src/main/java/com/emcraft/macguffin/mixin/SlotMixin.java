package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.MacGuffinContents;
import com.emcraft.macguffin.server.MacGuffinSavedData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
	/** The container this slot belongs to, shadowed from the target class. */
	@Shadow
	@Final
	public Container container;

	@Shadow
	public abstract int getContainerSlot();

	/**
	 * Refuses to place a MacGuffin (or anything holding one) in an ender chest or shulker.
	 *
	 *
	 * @param stack the stack being placed
	 * @param cir the callback; set to {@code false} to refuse
	 */
	@Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
	private void macguffin$mayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		if ((this.container instanceof PlayerEnderChestContainer ||
				this.container instanceof ShulkerBoxBlockEntity ||
				this.container instanceof ContainerEntity) &&
				MacGuffinContents.isOrHoldsMacGuffin(stack)) {
			cir.setReturnValue(false);
		}
	}

	/**
	 * Registers a stash when a MacGuffin is put into a block container (a double chest counts as the
	 * half it lands in). Removal is caught by {@code onTake} and by {@code MostWanted}'s check that
	 * the stash still holds it. Server side only.
	 *
	 * @param itemStack The stack being placed
	 * @param ci The injection callback.
	 */
	@Inject(method = "set", at = @At("HEAD"))
	private void macguffin$set(ItemStack itemStack, CallbackInfo ci) {
		if (!MacGuffinContents.isOrHoldsMacGuffin(itemStack)) {
			return;
		}
		BlockEntity block = macguffin$blockFor(this.container, getContainerSlot());
		if (block == null) {
			return; // Not a block container (player inventory, minecart, ...)
		}
		if (!block.hasLevel()) {
			Macguffin.LOGGER.warn("Could not get the level of BlockEntity while attempting to record stash.");
			return;
		}
		if (block.getLevel().isClientSide()) {
			return; // The client mirrors slot changes; only the server's copy counts.
		}
		MinecraftServer server = block.getLevel().getServer();
		MacGuffinSavedData.get(server).registerStash(
				server.overworld().getGameTime(),
				block.getBlockPos(),
				block.getLevel().dimension().identifier().toString()
		);
	}

	/** Finds the block entity that owns a container slot, looking into double chests. */
	private static BlockEntity macguffin$blockFor(Container container, int slot) {
		if (container instanceof BlockEntity block) {
			return block;
		}
		if (container instanceof CompoundContainer) {
			CompoundContainerAccessor halves = (CompoundContainerAccessor) container;
			Container first = halves.macguffin$getContainer1();
			return slot < first.getContainerSize()
					? macguffin$blockFor(first, slot)
					: macguffin$blockFor(halves.macguffin$getContainer2(), slot - first.getContainerSize());
		}
		return null;
	}

	/** Taking the MacGuffin out of any slot (click, number key, drop key) is a handoff. */
	@Inject(method = "onTake", at = @At("HEAD"))
	private void macguffin$onTake(Player player, ItemStack itemStack, CallbackInfo ci) {
		if (!player.level().isClientSide() && MacGuffinContents.isOrHoldsMacGuffin(itemStack)) {
			MinecraftServer server = player.level().getServer();
			MacGuffinSavedData.get(server).registerHandoff(
					server.overworld().getGameTime(),
					player.getUUID(),
					player.getName().getString()
			);
		}
	}

}
