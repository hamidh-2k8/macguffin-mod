package com.emcraft.factions;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Factions implements ModInitializer {
	public static final String MOD_ID = "factions";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		ConfigLoader.loadConfig();
		DBUtil.initialize();
		BountyManager.initialize();	
		BountyManager.registerTickEvent();
		BountyManager.registerCommands();
		RegionManager.registerTickEvent();
		OverlayManager.registerTickEvent();
				
	} 
}

