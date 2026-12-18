package com.emcraft.macguffin.item;

/** Formats cooldown durations for display. */
public final class DurationFormat {
	private DurationFormat() {
	}

	/**
	 * Formats milliseconds as e.g. "1h 2m 3s". Rounds up so a positive duration
	 * never shows as zero; non-positive input shows "0s".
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
