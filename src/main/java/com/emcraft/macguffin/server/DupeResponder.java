package com.emcraft.macguffin.server;

import com.emcraft.macguffin.item.BundleDelivery;
import com.emcraft.macguffin.item.Cooldown;
import com.emcraft.macguffin.item.MacGuffinContents;
import com.emcraft.macguffin.item.ModItems;
import com.emcraft.macguffin.network.DupeRequestPayload;
import com.emcraft.macguffin.network.DupeResultPayload;
import com.emcraft.macguffin.network.DupeResultPayload.Outcome;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;

/**
 * Server side of the dupe: receives a request, decides, delivers one ordinary bundle, records the
 * time, and replies with the outcome. Static; call {@link #register()} once at startup.
 *
 * <p>There is no holder check: whoever is holding the MacGuffin and asks is, by definition, the
 * holder. A request from a modified client can't skip the cooldown, because the server records the
 * dupe itself.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class DupeResponder {
	private DupeResponder() {
	}

	/** Starts listening for {@link DupeRequestPayload}. */
	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(DupeRequestPayload.TYPE,
				(payload, context) -> handle(context.player(), payload.hand()));
	}

	/**
	 * Handles one request on the server thread. Succeeds only if the player really holds a
	 * non-empty MacGuffin (with no MacGuffin inside), the cooldown is over, and the bundle was
	 * delivered. A refused or failed attempt leaves the item and its contents unchanged.
	 * A refusal for cooldown also puffs smoke at the player.
	 *
	 * @param player the server-side player who sent the request
	 * @param hand the hand they claim to be using
	 */
	static void handle(ServerPlayer player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		BundleContents contents = held.get(DataComponents.BUNDLE_CONTENTS);
		if (!held.is(ModItems.MACGUFFIN) || contents == null || contents.isEmpty()
				|| MacGuffinContents.containsMacGuffin(contents)) {
			reply(player, Outcome.FAILED, 0);
			return;
		}

		MinecraftServer server = player.level().getServer();
		long now = server.overworld().getGameTime();
		int remaining = Cooldown.remainingTicks(MacGuffinSavedData.get(server).lastDupeTick(), now);
		if (remaining > 0) {
			// Server-sent, so nearby players see the refusal too.
			player.level().sendParticles(ParticleTypes.SMOKE, player.getX(), player.getEyeY() - 0.3, player.getZ(), 8, 0.2, 0.2, 0.2, 0.01);
			reply(player, Outcome.COOLDOWN, remaining);
			return;
		}

		if (!BundleDelivery.give(player, BundleDelivery.createCopy(contents))) {
			reply(player, Outcome.FAILED, 0);
			return;
		}
		recordDupe(server);
		reply(player, Outcome.SUCCESS, 0);
	}

	/**
	 * The "dupe occurred" step: saves the current overworld game time as the latest dupe, which
	 * starts the cooldown. Called by the server itself after a successful delivery.
	 *
	 * @param server the server
	 */
	public static void recordDupe(MinecraftServer server) {
		MacGuffinSavedData.get(server).setLastDupeTick(server.overworld().getGameTime());
	}

	private static void reply(ServerPlayer player, Outcome outcome, int remainingTicks) {
		ServerPlayNetworking.send(player, new DupeResultPayload(outcome, remainingTicks));
	}
}
