package dev.couchcraft.context;

import static dev.couchcraft.context.PlayerContexts.player;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Nobody can be left with nothing to play with by what someone else chooses in a menu. */
class PadChangeTest {
	private final PlayerContext host = player(0);
	private final PlayerContext ana = player(1);
	private final PlayerContext ben = player(2);
	private final PlayerContext eva = player(3);

	@Test
	void aFreeOneIsForAnybody() {
		assertEquals(PadChange.FREE, PadChange.of(this.host, false, null));
		assertEquals(PadChange.FREE, PadChange.of(this.ana, true, null));
	}

	@Test
	void theirOwnChangesNothing() {
		assertEquals(PadChange.CURRENT, PadChange.of(this.ana, true, this.ana));
	}

	@Test
	void twoWhoHaveOneSwap() {
		assertEquals(PadChange.SWAP, PadChange.of(this.ana, true, this.ben));
		assertEquals(PadChange.SWAP, PadChange.of(this.ana, true, this.host));
		assertEquals(PadChange.SWAP, PadChange.of(this.host, true, this.ana));
	}

	@Test
	void theHostOnTheKeyboardCannotTakeTheOneOfAnyGuest() {
		for (PlayerContext guest : List.of(this.ana, this.ben, this.eva)) {
			assertEquals(PadChange.LEAVES_OUT, PadChange.of(this.host, false, guest));
		}
	}

	@Test
	void aGuestWhoLostTheirsCannotTakeThatOfAnother() {
		assertEquals(PadChange.LEAVES_OUT, PadChange.of(this.ana, false, this.ben));
		assertEquals(PadChange.LEAVES_OUT, PadChange.of(this.eva, false, this.ana));
	}

	/** Who still has the keyboard and mouse. */
	@Test
	void aGuestWhoLostTheirsCanTakeThatOfTheHost() {
		assertEquals(PadChange.HOST_TO_KEYBOARD, PadChange.of(this.ana, false, this.host));
	}

	@Test
	void onlyTheHostCanGoWithoutOne() {
		assertTrue(PadOwners.allows(this.host, null));
		assertFalse(PadOwners.allows(this.ana, null));
	}
}
