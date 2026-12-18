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
 * and creative pick-item never copies one. The tradeoff: a MacGuffin can't be moved by the
 * creative hotbar tabs; the normal inventory tab still works.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
	private void macguffin$guardCreativeSlot(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
		if (MacGuffinContents.isOrHoldsMacGuffin(packet.itemStack())) {
			ci.cancel();
			return;
		}
		int slot = packet.slotNum();
		if (slot >= 1 && slot <= 45 && MacGuffinContents.isOrHoldsMacGuffin(this.player.inventoryMenu.getSlot(slot).getItem())) {
			ci.cancel();
		}
	}

	@Inject(method = "tryPickItem", at = @At("HEAD"), cancellable = true)
	private void macguffin$noPickClone(ItemStack stack, CallbackInfo ci) {
		if (MacGuffinContents.isOrHoldsMacGuffin(stack)) {
			ci.cancel();
		}
	}
}
