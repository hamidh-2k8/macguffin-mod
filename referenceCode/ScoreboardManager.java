package com.emcraft.factions;

import com.nimbusds.jose.util.health.HealthStatus;

import net.minecraft.scoreboard.ScoreAccess;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ScoreboardManager {

    private static final String OBJECTIVE_NAME = "com.emcraft.factions.bounty_display";

    private static Scoreboard scoreboard;
    private static ScoreboardObjective objective;

    public static void clearObjective() {
        if (scoreboard == null || objective == null) {
            return;
        }

        scoreboard.removeObjective(objective);
    }

    public static void updatePlayerBounty(ServerPlayerEntity player, int bountyValue) {

        scoreboard = player.getEntityWorld().getServer().getScoreboard();
        objective = scoreboard.getNullableObjective(OBJECTIVE_NAME);

        if (objective == null) {
            objective = scoreboard.addObjective(
                OBJECTIVE_NAME,
                 ScoreboardCriterion.create("Bounty"),
                  Text.literal("Bounty"),
                   ScoreboardCriterion.RenderType.INTEGER,
                   true,
                   new StyledNumberFormat(Style.EMPTY.withColor(Formatting.GREEN).withBold(true).withFormatting())
                   
            );
            scoreboard.setObjectiveSlot(ScoreboardDisplaySlot.SIDEBAR, objective);
            scoreboard.setObjectiveSlot(ScoreboardDisplaySlot.BELOW_NAME, objective);
        }
        ScoreboardObjective healthObjective = scoreboard.getNullableObjective("com.emcraft.factions.health");
        if (healthObjective == null){
            healthObjective = scoreboard.addObjective(
                "com.emcraft.factions.health",
                ScoreboardCriterion.HEALTH,
                Text.literal("health"),
                ScoreboardCriterion.RenderType.HEARTS,
                true,
                null
            );
            scoreboard.setObjectiveSlot(ScoreboardDisplaySlot.LIST, healthObjective );
        }
        ScoreHolder holder = ScoreHolder.fromName(player.getName().getString());
        ScoreAccess score = scoreboard.getOrCreateScore(holder, objective);
        score.setScore(bountyValue);

    }

}