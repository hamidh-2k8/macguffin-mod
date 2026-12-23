package com.emcraft.macguffin.server;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.BundleDelivery;
import com.emcraft.macguffin.item.Cooldown;
import com.emcraft.macguffin.item.MacGuffinContents;
import com.emcraft.macguffin.item.ModItems;
import com.emcraft.macguffin.network.DupeRequestPayload;
import com.emcraft.macguffin.network.DupeResultPayload;
import com.emcraft.macguffin.network.DupeResultPayload.Outcome;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.Level;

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

	public static final ResourceKey<DamageType> MG_OTHER_DIMENSION = ResourceKey.create(
			Registries.DAMAGE_TYPE,
			Identifier.fromNamespaceAndPath(Macguffin.MOD_ID, "macguffin_other_dimension")
	);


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
		if (!held.is(ModItems.MACGUFFIN)) {
			reply(player, Outcome.FAILED, 0);
			return;
		}
		if (player.level().dimension().equals(Level.NETHER)) {
			ServerLevel serverLevel = player.level();
			Holder<DamageType> damageType = serverLevel.registryAccess()
					.lookupOrThrow(Registries.DAMAGE_TYPE)
					.getOrThrow(MG_OTHER_DIMENSION);

			DamageSource damageSource = new DamageSource(damageType, player.position());

			player.hurtServer(serverLevel, damageSource, 1000.0F);
			serverLevel.explode(null, null, null, player.getX(), player.getY(), player.getZ(),
					4.0f, true, Level.ExplosionInteraction.TNT);
			reply(player, Outcome.FAILED, 0);
			return;
		}

		BundleContents contents = held.get(DataComponents.BUNDLE_CONTENTS);
		if (contents == null || contents.isEmpty()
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

		if (!BundleDelivery.give(player, BundleDelivery.createCopy(contents, player.level()))) {
			reply(player, Outcome.FAILED, 0);
			return;
		}
		recordDupe(server);
		// Server-sent, so nearby players see and hear the dupe too.
		ServerLevel level = player.level();
		level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(),
				40, 0.4, 0.6, 0.4, 0.3);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.0F);
		reply(player, Outcome.SUCCESS, 0);
	}

	/**
	 * The "dupe occurred" step: saves the current overworld game time as the latest dupe, which
	 * starts the cooldown. Called by the server itself after a successful delivery.
	 *
	 * @param server the server
	 */
	public static void recordDupe(MinecraftServer server) {
		MacGuffinSavedData.get(server).registerDupe(server.overworld().getGameTime());
	}

	private static void reply(ServerPlayer player, Outcome outcome, int remainingTicks) {
		ServerPlayNetworking.send(player, new DupeResultPayload(outcome, remainingTicks));
	}
}
