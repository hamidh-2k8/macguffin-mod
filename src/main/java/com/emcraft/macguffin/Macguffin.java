package com.emcraft.macguffin;

import com.emcraft.macguffin.api.MacGuffinServices;
import com.emcraft.macguffin.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import com.emcraft.macguffin.item.MacGuffinProtection;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common (client and server) entrypoint: registers the item and the server-side hooks.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class Macguffin implements ModInitializer {
	/** The mod id, also used as the resource namespace. */
	public static final String MOD_ID = "macguffin";

	/** Shared logger, named after the mod id. */
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Registers the item and the lifecycle hooks. Runs once at mod initialization. */
	@Override
	public void onInitialize() {
		ModItems.register();
		// Covers both new drops and entities loaded from disk; the lifetime is also saved in the entity.
		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof ItemEntity item) {
				MacGuffinProtection.applyUnlimitedLifetime(item);
			}
		});
		// Drop any installed game state when a server stops so it never leaks across worlds.
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> MacGuffinServices.reset());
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
