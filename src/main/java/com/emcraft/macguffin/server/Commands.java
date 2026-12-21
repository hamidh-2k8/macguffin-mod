package com.emcraft.macguffin.server;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.BundleDelivery;
import com.emcraft.macguffin.item.MacGuffinIdentity;
import com.emcraft.macguffin.item.ModItems;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class Commands {

    private static final long CONFIRM_WINDOW_TICKS = 30 * 20L;
    private static final Map<UUID, Long> PENDING_RESETS = new HashMap<>();

    public static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            dispatcher.register(net.minecraft.commands.Commands.literal("releaseMacguffin")
                    .requires(PermissionPredicates.require(PermissionNode.of(Macguffin.MOD_ID, "command/release"), PermissionLevel.ADMINS))
                    .executes(Commands::startTheChaos)
            );
            dispatcher.register(net.minecraft.commands.Commands.literal("resetMacguffin")
                    .requires(PermissionPredicates.require(PermissionNode.of(Macguffin.MOD_ID, "command/reset"), PermissionLevel.ADMINS))
                    .executes(Commands::promptReset)
                    .then(net.minecraft.commands.Commands.literal("confirm")
                            .executes(Commands::confirmReset))
            );
        });
    }

    /**
     * Distributes the Macguffin to a random player on the server, kickstarting the chaos.
     */
    private static int startTheChaos(CommandContext<CommandSourceStack> context) {

        CommandSourceStack src = context.getSource();

        if (!src.isPlayer()) {
            return 0;
        }

        if (MacGuffinSavedData.get(src.getServer()).getHolderPlayer(src.getServer()).isPresent()) {

            Component resetButton = Component.literal("/resetMacguffin")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.AQUA)
                            .withBold(true)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent.RunCommand("/resetMacguffin"))
                            .withHoverEvent(new HoverEvent.ShowText(
                                    Component.literal("Clears all saved MacGuffin data"))));

            src.sendFailure(Component.literal("Macguffin has already been distributed. (")
                    .append(resetButton)
                    .append(") if this is an issue."));
            return 0;
        }

        PlayerList players = src.getServer().getPlayerList();

        ServerPlayer theChosenOne = players.getPlayers().get(new Random().nextInt(players.getPlayerCount()));

        ItemStack macGuffin = new ItemStack(ModItems.MACGUFFIN);
        MacGuffinIdentity.writeLastHolder(macGuffin, theChosenOne.getUUID());
        BundleDelivery.give(theChosenOne, macGuffin);

        MacGuffinSavedData.get(src.getServer()).registerHandoff(
                src.getServer().overworld().getGameTime(),
                theChosenOne.getUUID(),
                theChosenOne.getName().getString()
        );

        String chosenName = theChosenOne.getName().getString();
        Component broadcast = Component.literal("The Macguffin goes to " + chosenName + "!");
        Component title = Component.literal(chosenName);
        Component subtitle = Component.literal("is the first to recieve the Macguffin!");

        players.broadcastSystemMessage(broadcast, false);
        players.broadcastAll(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        players.broadcastAll(new ClientboundSetSubtitleTextPacket(subtitle));
        players.broadcastAll(new ClientboundSetTitleTextPacket(title));

        return 1;
    }

    /**
     * Warns an admin before resetting all stored MacGuffin data and sends a clickable confirmation
     * component valid for 30 seconds.
     */
    private static int promptReset(CommandContext<CommandSourceStack> context) {
        CommandSourceStack src = context.getSource();

        if (!src.isPlayer()) {
            return 0;
        }

        long expiresAt = src.getServer().overworld().getGameTime() + CONFIRM_WINDOW_TICKS;
        PENDING_RESETS.put(src.getPlayer().getUUID(), expiresAt);

        Component confirmButton = Component.literal("[CLICK TO CONFIRM RESET]")
                .withStyle(style -> style
                        .withColor(ChatFormatting.RED)
                        .withBold(true)
                        .withUnderlined(true)
                        .withClickEvent(new ClickEvent.RunCommand("/resetMacguffin confirm"))
                        .withHoverEvent(new HoverEvent.ShowText(
                                Component.literal("Permanently clears all saved MacGuffin data"))));

        Component warning = Component.literal(
                        "WARNING: This will wipe ALL stored MacGuffin data (holder, cooldown, stash location, and pending returns). ")
                .withStyle(ChatFormatting.YELLOW)
                .append(Component.literal("Only do this if the original MacGuffin was permanently lost due to a technical issue — if it still exists in the world, clearing data can cause duplicate MacGuffins or broken state.\n")
                        .withStyle(ChatFormatting.GOLD))
                .append(confirmButton)
                .append(Component.literal(" (expires in 30 seconds)")
                        .withStyle(ChatFormatting.GRAY));

        src.sendSystemMessage(warning);
        return 1;
    }

    /**
     * Clears all stored MacGuffin data if the caller has a non-expired confirmation pending.
     */
    private static int confirmReset(CommandContext<CommandSourceStack> context) {
        CommandSourceStack src = context.getSource();

        if (!src.isPlayer()) {
            return 0;
        }

        UUID id = src.getPlayer().getUUID();
        Long expiresAt = PENDING_RESETS.remove(id);
        long now = src.getServer().overworld().getGameTime();

        if (expiresAt == null || now > expiresAt) {
            src.sendFailure(Component.literal("No pending reset (or confirmation expired). Run /resetMacguffin first."));
            return 0;
        }

        MacGuffinSavedData.get(src.getServer()).clearAll();
        Macguffin.LOGGER.warn("Admin {} cleared all stored MacGuffin data via /resetMacguffin.", src.getTextName());
        src.sendSuccess(() -> Component.literal("All stored MacGuffin data has been cleared.").withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

}
