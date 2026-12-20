package com.emcraft.macguffin.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Registers the mod's two packet types. Must run on both client and server.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class ModPackets {
	private ModPackets() {
	}

	/** Registers {@link DupeRequestPayload} (client to server) and {@link DupeResultPayload} (server to client). */
	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(DupeRequestPayload.TYPE, DupeRequestPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DupeResultPayload.TYPE, DupeResultPayload.CODEC);
	}
}
