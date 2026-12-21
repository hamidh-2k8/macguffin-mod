package com.emcraft.macguffin.network;

import com.emcraft.macguffin.Macguffin;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

/**
 * Client to server: "I used the MacGuffin in this hand; try to duplicate it."
 *
 * <p>The server never trusts this beyond the hand: it re-checks the player's real held item,
 * the cooldown and delivery itself.
 *
 * @param offhand {@code true} if the item was used from the off hand, {@code false} for the main hand
 * @author Austin Benedicto
 * @version 1.0.0
 */
public record DupeRequestPayload(boolean offhand) implements CustomPacketPayload {
	/** Packet type id, {@code macguffin:dupe_request}. */
	public static final Type<DupeRequestPayload> TYPE = new Type<>(Macguffin.id("dupe_request"));

	/** Wire format: a single boolean. */
	public static final StreamCodec<RegistryFriendlyByteBuf, DupeRequestPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.BOOL, DupeRequestPayload::offhand, DupeRequestPayload::new);

	/**
	 * Returns the hand this request refers to.
	 *
	 * @return {@code OFF_HAND} if {@link #offhand()}, otherwise {@code MAIN_HAND}
	 */
	public InteractionHand hand() {
		return offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
	}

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
