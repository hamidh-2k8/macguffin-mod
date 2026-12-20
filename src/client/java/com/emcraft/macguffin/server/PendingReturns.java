package com.emcraft.macguffin.server;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.BundleDelivery;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Hands a MacGuffin back to a holder who was offline or dead when it needed returning.
 * Static; call {@link #register()} once at startup.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class PendingReturns {
	private PendingReturns() {
	}

	/** Delivers anything pending when a player joins or respawns. */
	public static void register() {
		ServerPlayerEvents.JOIN.register(PendingReturns::deliver);
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> deliver(newPlayer));
	}

	/**
	 * Keeps a MacGuffin for a player until they can receive it.
	 *
	 * @param server the server
	 * @param holder the player's UUID
	 * @param stack the stack to keep
	 */
	public static void stash(MinecraftServer server, UUID holder, ItemStack stack) {
		MacGuffinSavedData.get(server).addPending(holder, stack);
		Macguffin.LOGGER.info("MacGuffin is waiting to be returned to {}", holder);
	}

	/**
	 * Gives the player everything stashed for them. A stack that can't be delivered is stashed again.
	 *
	 * @param player the player who just joined or respawned
	 */
	public static void deliver(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		MacGuffinSavedData data = MacGuffinSavedData.get(server);
		for (ItemStack stack : data.takePending(player.getUUID())) {
			if (BundleDelivery.give(player, stack)) {
				player.sendOverlayMessage(Component.translatable("message.macguffin.returned"));
			} else {
				data.addPending(player.getUUID(), stack);
			}
		}
	}
}
