package com.emcraft.macguffin;

import static org.junit.jupiter.api.Assertions.*;

import com.emcraft.macguffin.api.MacGuffinGameState;
import com.emcraft.macguffin.api.MacGuffinGameState.Result;
import com.emcraft.macguffin.api.MacGuffinGameState.Status;
import com.emcraft.macguffin.item.DurationFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Checks the {@link MacGuffinGameState} contract as modelled by {@link FakeGameState}, and the
 * pure helpers. It does not exercise the item code itself.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
class GameStateContractTest {
	private static final UUID PLAYER = UUID.randomUUID();

	@Test
	void unavailableNeverDelivers() {
		boolean[] called = {false};
		Result r = MacGuffinGameState.unavailable().tryDuplicate(PLAYER, () -> called[0] = true);
		assertEquals(Status.UNAVAILABLE, r.status());
		assertFalse(called[0]);
	}

	@Test
	void deniedStatusesNeverInvokeDeliver() {
		for (Result denied : new Result[] {
				new Result(Status.COOLDOWN_ACTIVE, 1500),
				new Result(Status.NOT_HOLDER, 0),
				new Result(Status.UNAVAILABLE, 0)}) {
			FakeGameState fake = new FakeGameState(denied);
			assertEquals(denied, fake.tryDuplicate(PLAYER, () -> fail("deliver ran")));
			assertEquals(0, fake.deliverCalls);
		}
	}

	@Test
	void successDeliversExactlyOnce() {
		FakeGameState fake = new FakeGameState(new Result(Status.SUCCESS, 0));
		assertEquals(Status.SUCCESS, fake.tryDuplicate(PLAYER, () -> true).status());
		assertEquals(1, fake.deliverCalls);
	}

	@Test
	void failedDeliveryReportsDeliveryFailed() {
		FakeGameState fake = new FakeGameState(new Result(Status.SUCCESS, 0));
		assertEquals(Status.DELIVERY_FAILED, fake.tryDuplicate(PLAYER, () -> false).status());
	}

	@Test
	void resultRejectsInvalidDurations() {
		assertThrows(IllegalArgumentException.class, () -> new Result(Status.COOLDOWN_ACTIVE, 0));
		assertThrows(IllegalArgumentException.class, () -> new Result(Status.SUCCESS, 5));
	}

	@Test
	void durationFormatRoundsUpAndFormats() {
		assertEquals("1s", DurationFormat.format(1));
		assertEquals("1s", DurationFormat.format(1000));
		assertEquals("2s", DurationFormat.format(1001));
		assertEquals("1m 0s", DurationFormat.format(60_000));
		assertEquals("1h 2m 3s", DurationFormat.format(3_723_000));
		assertEquals("0s", DurationFormat.format(0));
	}
}
