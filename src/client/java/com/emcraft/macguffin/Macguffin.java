package com.emcraft.macguffin;

import com.emcraft.macguffin.item.MacGuffinProtection;
import com.emcraft.macguffin.item.ModItems;
import com.emcraft.macguffin.network.ModPackets;
import com.emcraft.macguffin.server.DupeResponder;
import com.emcraft.macguffin.server.PendingReturns;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entrypoint: registers the item, packets and the server-side hooks. The whole mod lives in the
 * client source set and is marked client-only, so it runs in singleplayer or a LAN host (whose
 * integrated server is part of the client) and is skipped by a dedicated server.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class Macguffin implements ModInitializer {
	/** The mod id, also used as the resource namespace. */
	public static final String MOD_ID = "macguffin";

	/** Shared logger, named after the mod id. */
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Registers the item, packets and hooks. Runs once at mod initialization. */
	@Override
	public void onInitialize() {
		ModItems.register();
		ModPackets.register();
		DupeResponder.register();
		PendingReturns.register();
		// Covers both new drops and entities loaded from disk; the lifetime is also saved in the entity.
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof ItemEntity item) {
				MacGuffinProtection.applyUnlimitedLifetime(item);
			}
		});
	}

	/**
	 * Builds an identifier in this mod's namespace.
	 *
	 * @param path the path part of the identifier
	 * @return {@code macguffin:<path>}
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
