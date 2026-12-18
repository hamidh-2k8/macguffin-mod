package com.emcraft.macguffin;

import com.emcraft.macguffin.api.MacGuffinGameState;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * Test-only game state that returns a scripted result and follows the delivery contract:
 * denied outcomes never run the callback; {@code SUCCESS} and {@code DELIVERY_FAILED} run it once.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
final class FakeGameState implements MacGuffinGameState {
	private final Result scripted;

	/** How many times the delivery callback has been run. */
	int deliverCalls;

	/**
	 * Creates a fake that answers with the given result.
	 *
	 * @param scripted the outcome to simulate
	 */
	FakeGameState(Result scripted) {
		this.scripted = scripted;
	}

	/** {@inheritDoc} */
	@Override
	public Result tryDuplicate(UUID playerId, BooleanSupplier deliver) {
		if (scripted.status() == Status.SUCCESS || scripted.status() == Status.DELIVERY_FAILED) {
			deliverCalls++;
			boolean delivered = deliver.getAsBoolean();
			return delivered ? new Result(Status.SUCCESS, 0) : new Result(Status.DELIVERY_FAILED, 0);
		}
		return scripted; // denied: deliver must never run
	}
}
