package com.emcraft.macguffin.api;

import java.util.Objects;

/**
 * Holds the {@link MacGuffinGameState} that the item code consults.
 *
 * <p>Fail-closed by default: until an implementation is installed, every request
 * is answered by {@link MacGuffinGameState#unavailable()}. The holder is cleared
 * whenever a server stops, so the owner of the real implementation must call
 * {@link #install(MacGuffinGameState)} on <em>every</em> server start (for
 * example on {@code SERVER_STARTED}), not once at mod initialization.
 *
 * <p>The state is a single static reference, which assumes one logical server per
 * JVM at a time (dedicated server, or one integrated server at a time).
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
public final class MacGuffinServices {
	private static volatile MacGuffinGameState gameState = MacGuffinGameState.unavailable();

	private MacGuffinServices() {
	}

	/**
	 * Installs the authoritative game-state implementation for the running server.
	 *
	 * @param state the implementation to consult; must not be {@code null}
	 * @throws NullPointerException if {@code state} is {@code null}
	 */
	public static void install(MacGuffinGameState state) {
		gameState = Objects.requireNonNull(state, "state");
	}

	/**
	 * Returns the service to consult for a duplication attempt.
	 *
	 * @return the installed implementation, or the fail-closed fallback if none is installed
	 */
	public static MacGuffinGameState gameState() {
		return gameState;
	}

	/** Restores the fail-closed fallback. Called automatically when a server stops. */
	public static void reset() {
		gameState = MacGuffinGameState.unavailable();
	}
}
