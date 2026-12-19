package com.emcraft.macguffin.network;

import com.emcraft.macguffin.Macguffin;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server to client: how a dupe attempt went, so the client can show a message.
 *
 * @param outcome the result of the attempt
 * @param remainingTicks ticks of cooldown left; only meaningful for {@link Outcome#COOLDOWN}, otherwise 0
 * @author Austin Benedicto
 * @version 1.0.0
 */
public record DupeResultPayload(Outcome outcome, int remainingTicks) implements CustomPacketPayload {
	/** What happened to a dupe attempt. */
	public enum Outcome {
		/** One ordinary bundle was delivered. */
		SUCCESS,
		/** Refused because the cooldown has not ended. */
		COOLDOWN,
		/** Didn't work for any other reason. */
		FAILED;

		/**
		 * Looks up an outcome by its wire id.
		 *
		 * @param id the ordinal sent over the network
		 * @return the matching outcome, or {@link #FAILED} for an unknown id
		 */
		static Outcome byId(int id) {
			Outcome[] all = values();
			return id >= 0 && id < all.length ? all[id] : FAILED;
		}
	}

	/** Packet type id, {@code macguffin:dupe_result}. */
	public static final Type<DupeResultPayload> TYPE = new Type<>(Macguffin.id("dupe_result"));

	/** Wire format: the outcome id, then the remaining ticks. */
	public static final StreamCodec<RegistryFriendlyByteBuf, DupeResultPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.idMapper(Outcome::byId, Outcome::ordinal), DupeResultPayload::outcome,
			ByteBufCodecs.VAR_INT, DupeResultPayload::remainingTicks,
			DupeResultPayload::new);

	/**
	 * Returns the packet type.
	 *
	 * @return {@link #TYPE}
	 */
	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
