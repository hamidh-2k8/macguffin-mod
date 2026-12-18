package com.emcraft.macguffin;

import com.emcraft.macguffin.api.MacGuffinGameState;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Test-only game state that returns a scripted result and follows the delivery contract. */
final class FakeGameState implements MacGuffinGameState {
	private final Result scripted;
	int deliverCalls;

	FakeGameState(Result scripted) {
		this.scripted = scripted;
	}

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
