package com.emcraft.macguffin.api;

import java.util.Objects;

/**
 * Holder for the server's {@link MacGuffinGameState}. Defaults to the fail-closed
 * {@link MacGuffinGameState#unavailable()} and is reset when the server stops.
 * 
 * @author Austin
 * @version 1.0
 */
public final class MacGuffinServices {

	private static volatile MacGuffinGameState gameState = MacGuffinGameState.unavailable();

	private MacGuffinServices() {
	}

	/** 
	 * Called by the game-state owner once its implementation is ready.
	 * @param state the game state implementation to install
	 */
	public static void install(MacGuffinGameState state) {
		gameState = Objects.requireNonNull(state, "state");
	}

	/** 
	 * Returns the installed service, or the fail-closed fallback.
	 * @return the installed game state, or the fail-closed fallback if none is installed
	 */
	public static MacGuffinGameState gameState() {
		return gameState;
	}

	/** 
	 * Restores the fail-closed fallback (called on server stop).
	 */
	public static void reset() {
		gameState = MacGuffinGameState.unavailable();
	}
}
