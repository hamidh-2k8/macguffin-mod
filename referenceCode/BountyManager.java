package com.emcraft.factions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class BountyManager {

    private static int tickTimer = 1;

    private static int tickInterval;
    private static int increment;
    private static int saveInterval;

    private static HashMap<String, Integer> bountyMap = new HashMap<>();
    
    public static void initialize() {

        Map<String, Integer> bountyConfig = ((Map<String, Integer>) ConfigLoader.getConfigEntry("bounties"));

        tickInterval = bountyConfig.get("tickInterval");
        increment = bountyConfig.get("increment");
        saveInterval = bountyConfig.get("saveInterval");

        if (!DBUtil.isInitialized()) {
            Factions.LOGGER.error("BountyManager couldn't load data. Database initialization failed or was not done.");
            return;
        }

        bountyMap = DBUtil.loadBountyList();
        Factions.LOGGER.info("BountyManager has loaded the saved bounty list.");

    }

    public static int getPlayerBounty(ServerPlayerEntity player) {
        return bountyMap.getOrDefault(player.getUuidAsString(), 0);
    }

    public static void registerTickEvent() {

        Factions.LOGGER.info("BountyManager is registering ServerTickEvent listener.");

        ServerTickEvents.START_SERVER_TICK.register((server) -> {

            PlayerManager playerManager = server.getPlayerManager();

            List<ServerPlayerEntity> players = playerManager.getPlayerList();
            
            if(tickTimer == tickInterval) {
                ScoreboardManager.clearObjective();

                for (ServerPlayerEntity player : players) {
                
                    int currentBounty = bountyMap.getOrDefault(player.getUuidAsString(), Integer.valueOf(0)).intValue();

                    bountyMap.put(player.getUuidAsString(), currentBounty + increment);
                    
                    ScoreboardManager.updatePlayerBounty(player, currentBounty + increment);

                }
            }

            if (tickTimer == saveInterval) {
                DBUtil.saveBountyList(bountyMap, playerManager);
            }

            if (tickTimer >= Math.max(saveInterval, tickInterval)) {
                tickTimer = 1;
            } else {
                tickTimer++;
            }
        });
    }

    public static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("bounty")
                .then(CommandManager.literal("add")
                    .then(CommandManager.argument("Amount", IntegerArgumentType.integer(0, 1000))
                        .then(CommandManager.argument("Player", StringArgumentType.string()).suggests(new PlayerSuggestionProvider())
                            .executes(BountyManager::bountyAddCommand))))
                .then(CommandManager.literal("set")
                    .then(CommandManager.argument("Amount", IntegerArgumentType.integer(0, 1000))
                        .then(CommandManager.argument("Player", StringArgumentType.string()).suggests(new PlayerSuggestionProvider())
                        .executes(BountyManager::bountySetCommand))))
            );
        });
    }

    private static int bountyAddCommand(CommandContext<ServerCommandSource> context) {

        if (!context.getSource().isExecutedByPlayer()) {
            return 0;
        }

        if (!context.getSource().hasElevatedPermissions()) {
            context.getSource().sendError(Text.literal("You can't just interfere with the global economy like that. What are you, a senator?"));
            context.getSource().getServer().getPlayerManager().broadcast(Text.literal(String.format("%s IS TRYING TO INTERFERE WITH THE ECONOMY!", context.getSource().getName())), true);
            return 0;
        }

        PlayerManager playerManager = context.getSource().getServer().getPlayerManager();
        ServerPlayerEntity player = playerManager.getPlayer(StringArgumentType.getString(context, "Player"));
        int currentBounty;

        try {
            currentBounty = bountyMap.get(player.getUuidAsString()).intValue();
        } catch (NullPointerException e) {
            context.getSource().sendError(Text.of(String.format("Error getting current bounty for player %s with error:\n$s", player.getName(), e)));
            return 0;
        }

        int bountyOffset = Integer.valueOf(IntegerArgumentType.getInteger(context, "Amount"));
        
        bountyMap.put(
            playerManager.getPlayer(StringArgumentType.getString(context, "Player")).getUuidAsString(),
            Integer.valueOf(currentBounty + bountyOffset)
        );

        DBUtil.saveBountyList(bountyMap, playerManager);
        ScoreboardManager.updatePlayerBounty(player, currentBounty + bountyOffset);

        context.getSource().sendFeedback(() -> Text.literal(String.format("Increased bounty of player %s by %d (now %d).", player.getName().getString(), bountyOffset, currentBounty + bountyOffset)), true);

        return 1;
    }

    private static int bountySetCommand(CommandContext<ServerCommandSource> context) {

        if (!context.getSource().isExecutedByPlayer()) {
            return 0;
        }

        if (!context.getSource().hasElevatedPermissions()) {
            context.getSource().sendError(Text.literal("You can't just interfere with the global economy like that. What are you, a senator?"));
            context.getSource().getServer().getPlayerManager().broadcast(Text.literal(String.format("%s IS TRYING TO INTERFERE WITH THE ECONOMY!", context.getSource().getName())), true);
            return 0;
        }

        PlayerManager playerManager = context.getSource().getServer().getPlayerManager();
        ServerPlayerEntity player = playerManager.getPlayer(StringArgumentType.getString(context, "Player"));
        int newBounty = Integer.valueOf(IntegerArgumentType.getInteger(context, "Amount"));

        bountyMap.put(player.getUuidAsString(), newBounty);

        DBUtil.saveBountyList(bountyMap, playerManager);
        ScoreboardManager.updatePlayerBounty(player, newBounty);

        context.getSource().sendFeedback(() -> Text.literal(String.format("Set bounty of player %s to %d.", player.getName().getString(), newBounty)), true);

        return 1;
    }

}
