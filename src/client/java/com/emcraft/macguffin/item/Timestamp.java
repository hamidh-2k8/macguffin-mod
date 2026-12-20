package com.emcraft.macguffin.item;

/**
 * A point or span of time measured in overworld game ticks (20 per second).
 *
 * <p>Game time is the overworld's {@code getGameTime()}: it counts server ticks and is not
 * changed by {@code /time set} or sleeping.
 *
 * @param ticks the number of ticks; zero or negative means "no time"
 * @author Austin Benedicto
 * @version 1.0.0
 */
public record Timestamp(int ticks) {
	/** Overworld ticks per second. */
	public static final int TICKS_PER_SECOND = 20;

	/**
	 * Formats the time as e.g. {@code "1h 2m 3s"}, rounding up to whole seconds so a positive
	 * time is never shown as zero.
	 *
	 * @return the formatted text; {@code "0s"} if {@code ticks} is zero or negative
	 */
	public String format() {
		if (ticks <= 0) {
			return "0s";
		}
		int totalSeconds = Math.ceilDiv(ticks, TICKS_PER_SECOND);
		int hours = totalSeconds / 3600;
		int minutes = (totalSeconds % 3600) / 60;
		int seconds = totalSeconds % 60;
		StringBuilder sb = new StringBuilder();
		if (hours > 0) {
			sb.append(hours).append("h ");
		}
		if (hours > 0 || minutes > 0) {
			sb.append(minutes).append("m ");
		}
		sb.append(seconds).append('s');
		return sb.toString();
	}

	/**
	 * Returns the formatted time.
	 *
	 * @return the same text as {@link #format()}
	 */
	@Override
	public String toString() {
		return format();
	}
}
