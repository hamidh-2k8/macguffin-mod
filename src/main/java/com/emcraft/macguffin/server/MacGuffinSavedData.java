package com.emcraft.macguffin.server;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.Cooldown;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.*;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.apache.logging.log4j.core.jmx.Server;

/**
 * World-saved state for the MacGuffin: the time of the latest dupe, and MacGuffins waiting to be
 * handed back to an offline (or dead) holder. Stored with the overworld's data, so it survives
 * restarts. Server thread only.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public class MacGuffinSavedData extends SavedData {
	private static final Codec<MacGuffinSavedData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.LONG.optionalFieldOf("last_dupe_timestamp", Cooldown.NEVER).forGetter(d -> d.lastDupeTimestamp),
			Codec.LONG.optionalFieldOf("last_stash_timestamp", Cooldown.NEVER).forGetter(d -> d.lastStashTimestamp),
			Codec.LONG.optionalFieldOf("last_handoff_timestamp", Cooldown.NEVER).forGetter(d -> d.lastHandoffTimestamp),
			Vec3i.CODEC.optionalFieldOf("last_stash_location").forGetter(d -> d.lastStashLocation),
			Codec.STRING.optionalFieldOf("last_stash_dimension").forGetter(d -> d.lastStashDimension),
			UUIDUtil.STRING_CODEC.optionalFieldOf("last_handoff_player_uuid").forGetter(d -> d.lastHandoffPlayerUUID),
			Codec.STRING.optionalFieldOf("last_handoff_player_name").forGetter(d -> d.lastHandoffPlayerName),
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC.listOf())
					.optionalFieldOf("pending_returns", Map.of()).forGetter(d -> d.pendingReturns)
	).apply(i, MacGuffinSavedData::new));

	/**
	 * The saved-data type. The fixer type is a stand-in: this mod has no data fixers, and the
	 * storage requires a non-null value.
	 */
	public static final SavedDataType<MacGuffinSavedData> TYPE = new SavedDataType<>(
			Macguffin.id("state"), MacGuffinSavedData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private long lastDupeTimestamp;
	private long lastStashTimestamp;
	private long lastHandoffTimestamp;
	private Optional<Vec3i> lastStashLocation;
	private Optional<String> lastStashDimension;
	private Optional<UUID> lastHandoffPlayerUUID;
	private Optional<String> lastHandoffPlayerName;
	private final Map<UUID, List<ItemStack>> pendingReturns = new HashMap<>();

	/** Creates empty state: no dupe yet, nothing pending. */
	public MacGuffinSavedData() {
		this(Cooldown.NEVER, Cooldown.NEVER, Cooldown.NEVER, Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Map.of());
	}

	private MacGuffinSavedData(long lastDupeTimestamp, long lastStashTimestamp, long lastHandoffTimestamp,
							   Optional<Vec3i> lastStashLocation, Optional<String> lastStashDimension,
							   Optional<UUID> lastHandoffPlayerUUID, Optional<String> lastHandoffPlayerName,
							   Map<UUID, List<ItemStack>> pending) {
		this.lastDupeTimestamp = lastDupeTimestamp;
		this.lastStashTimestamp = lastStashTimestamp;
		this.lastHandoffTimestamp = lastHandoffTimestamp;
		this.lastStashLocation = lastStashLocation;
		this.lastStashDimension = lastStashDimension;
		this.lastHandoffPlayerUUID = lastHandoffPlayerUUID;
		this.lastHandoffPlayerName = lastHandoffPlayerName;
		pending.forEach((uuid, stacks) -> this.pendingReturns.put(uuid, new ArrayList<>(stacks)));
	}

	/**
	 * Gets the state for a running server, creating it on first use.
	 *
	 * @param server the server
	 * @return the saved state (shared; mutate only on the server thread)
	 */
	public static MacGuffinSavedData get(MinecraftServer server) {
		return server.overworld().getDataStorage().computeIfAbsent(TYPE);
	}

	/**
	 * Returns the overworld game time of the latest successful dupe.
	 *
	 * @return the game time, or {@link Cooldown#NEVER} if none has happened
	 */
	public long lastDupeTick() {
		return lastDupeTimestamp;
	}

	/**
	 * Records the time of a successful dupe.
	 *
	 * @param tick the overworld game time of the dupe
	 */
	public void registerDupe(long tick) {
		this.lastDupeTimestamp = tick;
		setDirty();
	}

	/**
	 * Records the data of a stash
	 *
	 * @param tick the overworld game time of the stash
	 * @param pos the position of the container that was stashed to
	 */
	public void registerStash(long tick, Vec3i pos, String dimensionIdentifier) {
		this.lastStashTimestamp = tick;
		this.lastStashLocation = Optional.of(pos);
		this.lastStashDimension = Optional.of(dimensionIdentifier);
		setDirty();
	}

	/** Forgets the stash location: the MacGuffin has left the container it was stashed in. */
	public void clearStash() {
		if (this.lastStashLocation.isPresent()) {
			this.lastStashLocation = Optional.empty();
			this.lastStashDimension = Optional.empty();
			setDirty();
		}
	}

	public void registerHandoff(long tick, UUID playerUUID, String playerName) {
		this.lastHandoffTimestamp = tick;
		this.lastHandoffPlayerUUID = Optional.of(playerUUID);
		this.lastHandoffPlayerName = Optional.of(playerName);
		setDirty();
	}

	/**
	 * Whether the MacGuffin is currently sitting in the recorded stash (stashed after the latest
	 * handoff).
	 *
	 * @return {@code true} if a stash is recorded and is more recent than the last handoff
	 */
	public boolean isStashed() {
		return lastStashLocation.isPresent() && lastStashTimestamp > lastHandoffTimestamp;
	}

	public long lastStashTick() {
		return lastStashTimestamp;
	}

	public long lastHandoffTick() {
		return lastHandoffTimestamp;
	}

	public Optional<Vec3i> getStashLocation() {
		return lastStashLocation;
	}

	public Optional<String> getStashDimension() {
		return lastStashDimension;
	}

	public Optional<ServerPlayer> getHolderPlayer(MinecraftServer server) {
		return this.lastHandoffPlayerUUID.map(uuid -> server.getPlayerList().getPlayer(uuid));
	}

	public String getHolderName() {
		return this.lastHandoffPlayerName.orElse("No Holder");
	}

	/**
	 * Queues a MacGuffin to be handed to a player when they next join or respawn.
	 *
	 * @param holder the player's UUID
	 * @param stack the stack to keep (stored as given)
	 */
	public void addPending(UUID holder, ItemStack stack) {
		pendingReturns.computeIfAbsent(holder, k -> new ArrayList<>()).add(stack);
		setDirty();
	}

	/**
	 * Removes and returns everything queued for a player.
	 *
	 * @param holder the player's UUID
	 * @return the queued stacks, possibly empty
	 */
	public List<ItemStack> takePending(UUID holder) {
		List<ItemStack> stacks = pendingReturns.remove(holder);
		if (stacks == null) {
			return List.of();
		}
		setDirty();
		return stacks;
	}

	/**
	 * Resets all stored MacGuffin state to its default empty values. Intended only for admin
	 * recovery when the MacGuffin has been permanently lost due to a technical issue.
	 */
	public void clearAll() {
		this.lastDupeTimestamp = Cooldown.NEVER;
		this.lastStashTimestamp = Cooldown.NEVER;
		this.lastHandoffTimestamp = Cooldown.NEVER;
		this.lastStashLocation = Optional.empty();
		this.lastStashDimension = Optional.empty();
		this.lastHandoffPlayerUUID = Optional.empty();
		this.lastHandoffPlayerName = Optional.empty();
		this.pendingReturns.clear();
		setDirty();
	}
}
