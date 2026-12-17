package com.emcraft.factions;

import java.util.Optional;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class OverlayManager {
    

    public static void registerTickEvent() {

        Factions.LOGGER.info("OverlayManager is registering ServerTickEvent listener.");

        ServerTickEvents.START_SERVER_TICK.register((server) -> {
            
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                String bounty = Integer.toString(BountyManager.getPlayerBounty(player));
                Optional<Region> region = Region.getPlayerRegion(RegionManager.getRegions(), player.getEntityPos());
                String regionDisplayName = region.isPresent() ? region.get().getDisplayName() : "OUT OF BOUNDS";
                String pos = String.format("(%d, %d, %d)", player.getBlockPos().getX(), player.getBlockPos().getY(), player.getBlockPos().getZ());

                String overlayString = String.format("Current Bounty: %s | Region: %s | Coords: %s", bounty, regionDisplayName, pos);

                player.sendMessage(Text.literal(overlayString), true);
            }

        });
    }

}
