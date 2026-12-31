package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ListButtonTest {
	private final ListButton button = new ListButton();

	private ListButton.Act update(final boolean pressed, final boolean held, final boolean hasKeys, final long now) {
		return this.button.update(pressed, held, () -> hasKeys, now);
	}

	@Test
	void aTapOpensTheKeys() {
		assertEquals(ListButton.Act.NOTHING, this.update(true, true, true, 0L));
		assertEquals(ListButton.Act.OPEN_KEYS, this.update(false, false, true, 100L));
		assertEquals(ListButton.Act.NOTHING, this.update(false, false, true, 200L));
	}

	@Test
	void heldDownItShowsTheListUntilItIsLetGoOf() {
		this.update(true, true, true, 0L);
		assertEquals(ListButton.Act.SHOW_LIST, this.update(false, true, true, ListButton.HOLD_MILLIS));
		assertEquals(ListButton.Act.NOTHING, this.update(false, true, true, ListButton.HOLD_MILLIS + 50L));
		assertEquals(ListButton.Act.HIDE_LIST, this.update(false, false, true, ListButton.HOLD_MILLIS + 100L));
	}

	@Test
	void withoutKeysTheListComesAtOnce() {
		assertEquals(ListButton.Act.SHOW_LIST, this.update(true, true, false, 0L));
		assertEquals(ListButton.Act.HIDE_LIST, this.update(false, false, false, 50L));
	}

	/** Pausing with BACK down, or leaving with BACK and START. */
	@Test
	void whatWasHeldBeforeAMenuDoesNotCount() {
		this.update(true, true, true, 0L);
		this.button.stop();
		assertEquals(ListButton.Act.NOTHING, this.update(false, true, true, 1_000L));
		assertEquals(ListButton.Act.NOTHING, this.update(false, false, true, 1_100L));
	}
}
