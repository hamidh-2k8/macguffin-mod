package com.emcraft.factions;

import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class RegionManager {        
    private static List<Region> regionsList = new ArrayList<>();

    private static HashMap<UUID, Optional<Region>> lastRegionMap = new HashMap<>();

    public static void registerTickEvent() {

        // HOLY TYPE SAFETY
        Map<String, Map<String, Object>> regionsConfig = ((Map<String, Map<String, Object>>) ConfigLoader.getConfigEntry("regions"));

        for (Map<String, Object> regionConfig : regionsConfig.values()) {
            String displayName = (String) regionConfig.get("displayName");

            int xMin = (int) regionConfig.get("xMin");
            int xMax = (int) regionConfig.get("xMax");

            int zMin = (int) regionConfig.get("zMin");
            int zMax = (int) regionConfig.get("zMax");

            Region region = new Region(xMin, xMax, zMin, zMax, displayName);

            regionsList.add(region);
        }

        Factions.LOGGER.info("List of Regions: {}", regionsList.toString());
        Factions.LOGGER.info("Size of REGIONS: {}", regionsList.size());

        ServerTickEvents.END_SERVER_TICK.register(server -> {
                RegionManager.tick(server.getPlayerManager().getPlayerList());
            });
    }

    private static void tick(Iterable<ServerPlayerEntity> players) {

        for (ServerPlayerEntity player : players) {
            Optional<Region> currentRegion = Region.getPlayerRegion(regionsList, player.getEntityPos());
            Optional<Region> lastRegion = lastRegionMap.get(player.getUuid());

            if (lastRegion == null) { lastRegion = Optional.empty(); }

            if (currentRegion.isPresent() && !currentRegion.equals(lastRegion)) {
                sendZoneTitle(player, currentRegion.get().getDisplayName());
            } else if (currentRegion.isEmpty() && lastRegion.isPresent()) {
                sendZoneTitle(player, "An Out-Of-Bounds Region.");
            }

            lastRegionMap.put(player.getUuid(), currentRegion);
        }
    }

    public static List<Region> getRegions() { return regionsList; }

    private static void sendZoneTitle(ServerPlayerEntity player, String regionDisplayName) {

        player.networkHandler.sendPacket(new TitleS2CPacket(Text.literal("Entering Zone!")));
        player.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(String.format("You are now in %s", regionDisplayName))));

    }
}


