package com.emcraft.macguffin.client;

import net.fabricmc.api.ClientModInitializer;

/**
 * Client-only entrypoint: wires up the dupe request/response handling. The item itself reuses
 * vanilla bundle rendering.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class MacguffinClient implements ClientModInitializer {
	/** Registers the client's dupe handling. */
	@Override
	public void onInitializeClient() {
		DupeRequests.register();
	}
}
