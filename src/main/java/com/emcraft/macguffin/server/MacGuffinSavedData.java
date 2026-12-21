package com.emcraft.macguffin.server;

import com.emcraft.macguffin.Macguffin;
import com.emcraft.macguffin.item.Cooldown;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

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
			Codec.LONG.optionalFieldOf("last_dupe_tick", Cooldown.NEVER).forGetter(d -> d.lastDupeTick),
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, ItemStack.CODEC.listOf())
					.optionalFieldOf("pending_returns", Map.of()).forGetter(d -> d.pendingReturns)
	).apply(i, (last, pending) -> new MacGuffinSavedData(last, pending)));

	/**
	 * The saved-data type. The fixer type is a stand-in: this mod has no data fixers, and the
	 * storage requires a non-null value.
	 */
	public static final SavedDataType<MacGuffinSavedData> TYPE = new SavedDataType<>(
			Macguffin.id("state"), MacGuffinSavedData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	private long lastDupeTick;
	private final Map<UUID, List<ItemStack>> pendingReturns = new HashMap<>();

	/** Creates empty state: no dupe yet, nothing pending. */
	public MacGuffinSavedData() {
		this(Cooldown.NEVER, Map.of());
	}

	private MacGuffinSavedData(long lastDupeTick, Map<UUID, List<ItemStack>> pending) {
		this.lastDupeTick = lastDupeTick;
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
		return lastDupeTick;
	}

	/**
	 * Records the time of a successful dupe.
	 *
	 * @param tick the overworld game time of the dupe
	 */
	public void setLastDupeTick(long tick) {
		this.lastDupeTick = tick;
		setDirty();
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
}
