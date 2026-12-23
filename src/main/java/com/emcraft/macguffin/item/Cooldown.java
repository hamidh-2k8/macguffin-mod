package com.emcraft.macguffin.item;

/**
 * Cooldown arithmetic between dupes, in overworld game ticks. Pure and side-effect free.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class Cooldown {
	/** Marks "no dupe has happened yet", so no cooldown applies. */
	public static final long NEVER = Long.MIN_VALUE;

	/** Length of the cooldown after a successful dupe: one hour of game time. */
	public static final int COOLDOWN_TICKS = 24_000;

	private Cooldown() {
	}

	/**
	 * Computes how long a player must still wait.
	 *
	 * @param lastDupeTick game time of the latest successful dupe, or {@link #NEVER}
	 * @param now the current overworld game time
	 * @return the remaining ticks, from 1 to {@link #COOLDOWN_TICKS}, or 0 if a dupe is allowed.
	 *         If the clock is behind {@code lastDupeTick} (e.g. a restored backup) the result is
	 *         capped at {@link #COOLDOWN_TICKS}.
	 */
	public static int remainingTicks(long lastDupeTick, long now) {
		if (lastDupeTick == NEVER) {
			return 0;
		}
		long remaining = lastDupeTick + COOLDOWN_TICKS - now;
		if (remaining <= 0) {
			return 0;
		}
		return (int) Math.min(remaining, COOLDOWN_TICKS);
	}
}
