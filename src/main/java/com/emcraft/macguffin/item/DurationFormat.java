package com.emcraft.macguffin.item;

/**
 * Formats cooldown durations for player-facing messages.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class DurationFormat {
	private DurationFormat() {
	}

	/**
	 * Formats a duration such as {@code "1h 2m 3s"}, rounding up to whole seconds so a
	 * positive duration is never shown as zero.
	 *
	 * @param millis the duration in milliseconds
	 * @return the formatted text; {@code "0s"} if {@code millis} is zero or negative
	 */
	public static String format(long millis) {

		if (millis <= 0) {
			return "0s";
		}

		long totalSeconds = Math.ceilDiv(millis, 1000L);
		long hours = totalSeconds / 3600;
		long minutes = (totalSeconds % 3600) / 60;
		long seconds = totalSeconds % 60;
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
}
