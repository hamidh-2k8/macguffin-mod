package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.MacGuffinContents;
import com.emcraft.macguffin.server.MacGuffinSavedData;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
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
	 * Registers a stash when an item is deposited into a block container.
	 * @param itemStack The stack being placed
	 * @param ci The injection callback.
	 */
	@Inject(method = "set", at = @At("HEAD"))
	private void macguffin$set(ItemStack itemStack, CallbackInfo ci) {
		if (MacGuffinContents.isOrHoldsMacGuffin(itemStack) &&
				container instanceof BlockEntity block // Is the current container a block (like a Chest or Barrel)?
		) {
			if (!block.hasLevel()) {
				Macguffin.LOGGER.warn("Could not get the level of BlockEntity while attempting to record stash.");
				return;
			}
			MinecraftServer server = block.getLevel().getServer();
			String dimension = block.getLevel().dimension().identifier().toString();
			Vec3i pos = block.getBlockPos();

			MacGuffinSavedData.get(server).registerStash(
					server.overworld().getGameTime(),
					pos,
					dimension
			);

		}
	}

	@Inject(method = "onTake", at = @At("HEAD"))
	private void macguffin$onTake(Player player, ItemStack itemStack, CallbackInfo ci) {
		if (MacGuffinContents.isOrHoldsMacGuffin(itemStack)) {
			MinecraftServer server = player.level().getServer();
			MacGuffinSavedData.get(server).registerHandoff(
					server.overworld().getGameTime(),
					player.getUUID(),
					player.getName().getString()
			);
		}
	}

}
