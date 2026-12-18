package com.emcraft.macguffin.mixin;

import com.emcraft.macguffin.item.MacGuffinContents;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Creative-mode packets trust the client's item. Packets that carry a MacGuffin (clone/mint,
 * including the drop path) or that overwrite a slot holding one (deletion) are ignored,
 * and creative pick-item never copies one.
 *
 * <p>Tradeoffs: a MacGuffin can't be moved by the creative hotbar tabs (the normal inventory
 * tab still works). An ignored slot packet is followed by a full inventory resync so the client
 * does not keep showing the change it predicted.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	/** The connected player, shadowed from the target class. */
	@Shadow
	public ServerPlayer player;

	/**
	 * Ignores creative slot packets that would clone, mint or delete a MacGuffin.
	 *
	 * @param packet the client's packet (slot number and claimed stack)
	 * @param ci the callback; cancelled to ignore the packet
	 */
	@Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
	private void macguffin$guardCreativeSlot(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
		if (MacGuffinContents.isOrHoldsMacGuffin(packet.itemStack())) {
			ci.cancel();
			this.player.inventoryMenu.sendAllDataToRemote(); // undo the client's predicted change
			return;
		}
		
		int slot = packet.slotNum();
		if (slot >= 1 && slot <= 45 && MacGuffinContents.isOrHoldsMacGuffin(this.player.inventoryMenu.getSlot(slot).getItem())) {
			ci.cancel();
			this.player.inventoryMenu.sendAllDataToRemote(); // undo the client's predicted change
		}
	}

	/**
	 * Stops creative pick-item (middle-click on a block or entity) from copying a MacGuffin.
	 *
	 * @param stack the stack vanilla is about to give the player
	 * @param ci the callback; cancelled to give nothing
	 */
	@Inject(method = "tryPickItem", at = @At("HEAD"), cancellable = true)
	private void macguffin$noPickClone(ItemStack stack, CallbackInfo ci) {
		if (MacGuffinContents.isOrHoldsMacGuffin(stack)) {
			ci.cancel();
		}
	}
}
