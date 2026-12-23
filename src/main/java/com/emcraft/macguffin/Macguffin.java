package com.emcraft.macguffin;

import com.emcraft.macguffin.item.MacGuffinProtection;
import com.emcraft.macguffin.item.ModItems;
import com.emcraft.macguffin.network.ModPackets;
import com.emcraft.macguffin.server.Commands;
import com.emcraft.macguffin.server.DupeResponder;
import com.emcraft.macguffin.server.DisplayedName;
import com.emcraft.macguffin.server.PendingReturns;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Macguffin implements ModInitializer {
	public static final String MOD_ID = "macguffin";
	public static final Logger LOGGER = LoggerFactory.getLogger("EMCraft MacGuffin Mod");

	/** Registers the item, packets and hooks. Runs once at mod initialization. */
	@Override
	public void onInitialize() {
		LOGGER.info("Initializing EMCraft MacGuffin Mod");
		ModItems.register();
		ModPackets.register();
		DupeResponder.register();
		PendingReturns.register();
		DisplayedName.register();
		Commands.registerCommands();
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
