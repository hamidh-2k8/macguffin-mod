package com.emcraft.macguffin;

import com.emcraft.macguffin.api.MacGuffinServices;
import com.emcraft.macguffin.item.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common (client and server) entrypoint: registers items and server lifecycle hooks. */
public class Macguffin implements ModInitializer {
	public static final String MOD_ID = "macguffin";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModItems.register();
		// Drop any installed game state when a server stops so it never leaks across worlds.
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> MacGuffinServices.reset());
	}

	/** Builds an identifier in this mod's namespace. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
