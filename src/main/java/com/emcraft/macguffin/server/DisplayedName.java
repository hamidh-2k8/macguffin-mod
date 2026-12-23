package com.emcraft.macguffin.server;

import com.emcraft.macguffin.item.Cooldown;
import com.emcraft.macguffin.item.MacGuffinContents;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.network.chat.numbers.BlankFormat;

/**
 * Shows the "most wanted" player (the latest MacGuffin holder) in a boss bar and on the sidebar
 * scoreboard. Once the MacGuffin has sat stashed for over a game day, the location of the container
 * it is stored in is revealed, until it is taken out again. Static; call {@link #register()} once at startup.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class DisplayedName {
	private static final String OBJECTIVE_NAME = "macguffin_most_wanted";
	private static final long DAY_TICKS = 24_000L;
	private static final int UPDATE_INTERVAL = 20;

	private static final ServerBossEvent BAR = new ServerBossEvent(java.util.UUID.randomUUID(),
			Component.literal("Most Wanted: No Holder"),
			BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
	private static List<String> lastLines = List.of();

	private DisplayedName() {
	}

	/** Starts the once-a-second refresh. */
	public static void register() {
		BAR.setProgress(1.0F);
		ServerLifecycleEvents.SERVER_STARTED.register(server -> lastLines = List.of());
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			updateHealth(server);
			if (server.getTickCount() % UPDATE_INTERVAL == 0) {
				update(server);
			}
		});
	}

	/**
	 * Fills the bar to match the holder's health. Runs every tick so it tracks damage live; the bar
	 * stays full when nobody holds the MacGuffin or the holder is offline.
	 */
	private static void updateHealth(MinecraftServer server) {
		float progress = MacGuffinSavedData.get(server).getHolderPlayer(server)
				.filter(p -> p.getMaxHealth() > 0)
				.map(p -> p.getHealth() / p.getMaxHealth())
				.orElse(1.0F);
		BAR.setProgress(Math.max(0.0F, Math.min(1.0F, progress)));
	}

	/**
	 * Keeps the holder glowing. The effect lasts 3 seconds and is refreshed every second, so it
	 * wears off by itself shortly after the MacGuffin changes hands; no cleanup is needed.
	 */
	private static void applyGlow(MinecraftServer server, MacGuffinSavedData data) {
		data.getHolderPlayer(server).ifPresent(p ->
				p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false, true)));
	}

	private static void update(MinecraftServer server) {
		MacGuffinSavedData data = MacGuffinSavedData.get(server);
		long now = server.overworld().getGameTime();
		verifyStash(server, data, now);

		boolean revealed = data.getStashLocation().isPresent()
				&& data.lastStashTick() != Cooldown.NEVER
				&& data.lastStashTick() > data.lastHandoffTick()
				&& now - data.lastStashTick() > DAY_TICKS;

		String holder = data.getHolderName();
		String stashPos = data.getStashLocation()
				.map(pos -> format(data.getStashDimension().orElse("unknown"), pos))
				.orElse("unknown");

		MutableComponent title = revealed
				? Component.literal("Current Holder: " + holder + " | Stash: " + stashPos)
				: Component.literal("Current Holder: " + holder);

		title = title.withStyle(style -> style.withBold(true));

		BAR.setName(title);
		applyGlow(server, data);

		// Everyone online sees the bar; addPlayer is a no-op for players already added.
		List<ServerPlayer> online = server.getPlayerList().getPlayers();
		for (ServerPlayer p : new ArrayList<>(BAR.getPlayers())) {
			if (!online.contains(p)) {
				BAR.removePlayer(p);
			}
		}
		online.forEach(BAR::addPlayer);

		List<String> lines = new ArrayList<>();
		lines.add("Current Holder: " + holder);
		lines.add("Cooldown: " + formatTicks(Cooldown.remainingTicks(data.lastDupeTick(), now)));
		if (revealed) {
			lines.add("Stash: " + stashPos);
		}
		updateScoreboard(server.getScoreboard(), lines);
	}

	/**
	 * Makes sure the recorded stash still holds the MacGuffin. Catches every way it can leave
	 * (shift-click, hoppers, broken chest, ...), not just the ones with a hook. When it has left, the
	 * stash is cleared and, if a player now carries it, a handoff to them is recorded.
	 */
	private static void verifyStash(MinecraftServer server, MacGuffinSavedData data, long now) {
		Optional<Vec3i> location = data.getStashLocation();
		Optional<String> dimension = data.getStashDimension();
		if (location.isEmpty() || dimension.isEmpty() || data.lastStashTick() <= data.lastHandoffTick()) {
			return;
		}
		Identifier dimensionId = Identifier.tryParse(dimension.get());
		ServerLevel level = dimensionId == null ? null
				: server.getLevel(ResourceKey.create(Registries.DIMENSION, dimensionId));
		BlockPos pos = new BlockPos(location.get().getX(), location.get().getY(), location.get().getZ());
		if (level == null || !level.isLoaded(pos)) {
			return; // An unloaded chunk can't change, so the stash is still where it was.
		}
		if (level.getBlockEntity(pos) instanceof Container container && containerHolds(container)) {
			return;
		}

		data.clearStash();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (playerHolds(player)) {
				data.registerHandoff(now, player.getUUID(), player.getName().getString());
				return;
			}
		}
	}

	private static boolean containerHolds(Container container) {
		for (int i = 0; i < container.getContainerSize(); i++) {
			if (MacGuffinContents.isOrHoldsMacGuffin(container.getItem(i))) {
				return true;
			}
		}
		return false;
	}

	private static boolean playerHolds(ServerPlayer player) {
		return containerHolds(player.getInventory())
				|| MacGuffinContents.isOrHoldsMacGuffin(player.containerMenu.getCarried());
	}

	private static void updateScoreboard(Scoreboard scoreboard, List<String> lines) {
		if (lines.equals(lastLines)) {
			return;
		}
		Objective objective = scoreboard.getObjective(OBJECTIVE_NAME);
		if (objective == null) {
			objective = scoreboard.addObjective(OBJECTIVE_NAME, ObjectiveCriteria.DUMMY,
					Component.literal("MacGuffin"), ObjectiveCriteria.RenderType.INTEGER,
					false, BlankFormat.INSTANCE);
		}
		scoreboard.setDisplayObjective(DisplaySlot.SIDEBAR, objective);
		// Remove any entries actually stored on the objective (including stale ones persisted in
		// scoreboard.dat from a previous session) that are no longer part of the current lines.
		for (PlayerScoreEntry entry : new ArrayList<>(scoreboard.listPlayerScores(objective))) {
			if (!lines.contains(entry.owner())) {
				scoreboard.resetSinglePlayerScore(ScoreHolder.forNameOnly(entry.owner()), objective);
			}
		}
		for (int i = 0; i < lines.size(); i++) {
			scoreboard.getOrCreatePlayerScore(ScoreHolder.forNameOnly(lines.get(i)), objective)
					.set(lines.size() - i);
		}
		lastLines = List.copyOf(lines);
	}

	private static String format(String dimension, Vec3i pos) {
		return dimension + " (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
	}

	private static String formatTicks(int ticks) {
		if (ticks <= 0) {
			return "Ready";
		}
		int seconds = ticks / 20;
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}
}
