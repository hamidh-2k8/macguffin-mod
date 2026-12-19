package com.emcraft.macguffin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.emcraft.macguffin.item.Cooldown;
import com.emcraft.macguffin.item.Timestamp;
import org.junit.jupiter.api.Test;

/**
 * Tests the pure time helpers. These do not exercise the item, packets or mixins.
 *
 * @author Austin Benedicto
 * @version 1.0.0
 */
class TimestampTest {
	@Test
	void formatRoundsUpToWholeSeconds() {
		assertEquals("1s", new Timestamp(1).format());
		assertEquals("1s", new Timestamp(20).format());
		assertEquals("2s", new Timestamp(21).format());
	}

	@Test
	void formatBuildsMinutesAndHours() {
		assertEquals("1m 0s", new Timestamp(1200).format());
		assertEquals("1h 2m 3s", new Timestamp((3600 + 120 + 3) * 20).format());
		assertEquals("1h 0m 0s", new Timestamp(72_000).format());
	}

	@Test
	void nonPositiveIsZero() {
		assertEquals("0s", new Timestamp(0).format());
		assertEquals("0s", new Timestamp(-5).format());
	}

	@Test
	void toStringMatchesFormat() {
		assertEquals("1m 0s", new Timestamp(1200).toString());
	}

	@Test
	void noCooldownBeforeFirstDupe() {
		assertEquals(0, Cooldown.remainingTicks(Cooldown.NEVER, 123));
	}

	@Test
	void cooldownCountsDownAndEnds() {
		assertEquals(Cooldown.COOLDOWN_TICKS, Cooldown.remainingTicks(1000, 1000));
		assertEquals(Cooldown.COOLDOWN_TICKS - 50, Cooldown.remainingTicks(1000, 1050));
		assertEquals(1, Cooldown.remainingTicks(1000, 1000 + Cooldown.COOLDOWN_TICKS - 1));
		assertEquals(0, Cooldown.remainingTicks(1000, 1000 + Cooldown.COOLDOWN_TICKS));
	}

	@Test
	void clockBehindLastDupeIsCapped() {
		assertEquals(Cooldown.COOLDOWN_TICKS, Cooldown.remainingTicks(1_000_000, 5));
	}
}
