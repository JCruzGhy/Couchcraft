package dev.couchcraft.context;

import static dev.couchcraft.context.PlayerContexts.player;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Who a controller that presses START goes to when someone has lost theirs. */
class ReturningControllerTest {
	private final PlayerContext host = player(0);
	private final PlayerContext ana = player(1);
	private final PlayerContext ben = player(2);
	private final List<PlayerContext> players = List.of(this.host, this.ana, this.ben);

	@Test
	void itReturnsToWhoeverPlayedWithIt() {
		this.ana.lastDevice = "pad-1";
		this.ben.lastDevice = "pad-2";

		assertSame(this.ben, PadOwners.guestWaitingFor(this.players, "pad-2"));
	}

	@Test
	void aNewControllerGoesToTheFirstGuestWithoutOne() {
		assertSame(this.ana, PadOwners.guestWaitingFor(this.players, "pad-9"));
	}

	@Test
	void itNeverGoesToTheHost() {
		this.host.lastDevice = "pad-1";

		assertNull(PadOwners.guestWaitingFor(List.of(this.host), "pad-1"));
	}
}
