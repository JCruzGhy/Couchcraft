package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ButtonRepeatTest {
	private static final long START = 1_000L;
	private final ButtonRepeat repeat = new ButtonRepeat();

	@Test
	void aTapActsOnce() {
		assertTrue(this.repeat.acts(true, true, START));
		assertFalse(this.repeat.acts(false, true, START + 50L));
		assertFalse(this.repeat.acts(false, false, START + 100L));
		assertFalse(this.repeat.acts(false, false, START + 5_000L));
	}

	@Test
	void holdingItActsAgainAfterAWhile() {
		this.repeat.acts(true, true, START);
		long first = START + ButtonRepeat.DELAY_MILLIS;
		assertFalse(this.repeat.acts(false, true, first - 1L));
		assertTrue(this.repeat.acts(false, true, first));
		assertFalse(this.repeat.acts(false, true, first + 1L));
		assertTrue(this.repeat.acts(false, true, first + ButtonRepeat.INTERVAL_MILLIS));
	}

	@Test
	void aButtonThatWasAlreadyDownDoesNothing() {
		assertFalse(this.repeat.acts(false, true, START));
		assertFalse(this.repeat.acts(false, true, START + 5_000L));
	}

	@Test
	void stoppingNeedsANewPress() {
		this.repeat.acts(true, true, START);
		this.repeat.stop();
		assertFalse(this.repeat.acts(false, true, START + 5_000L));
		assertTrue(this.repeat.acts(true, true, START + 6_000L));
	}
}
