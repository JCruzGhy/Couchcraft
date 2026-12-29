package dev.couchcraft.context;

import static dev.couchcraft.context.PlayerContexts.player;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Who a controller goes to when someone has lost theirs. */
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
	void aLostControllerComesBackOnItsOwn() {
		this.host.lastDevice = "pad-1";
		this.host.lostPad = true;
		this.ben.lastDevice = "pad-2";
		this.ben.lostPad = true;

		assertSame(this.host, PadOwners.whoLost(this.players, "pad-1", true));
		assertSame(this.ben, PadOwners.whoLost(this.players, "pad-2", true));
		assertNull(PadOwners.whoLost(this.players, "pad-9", true));
	}

	@Test
	void onWindowsItCanComeBackInAnotherPlace() {
		this.ana.lastDevice = "usb:2dc8:310a:XInput#1";
		this.ana.lostPad = true;

		assertSame(this.ana, PadOwners.whoLost(this.players, "usb:2dc8:310a:XInput#0", true));
	}

	@Test
	void whoeverHadThatPlaceComesFirst() {
		this.ana.lastDevice = "usb:2dc8:310a:XInput#1";
		this.ana.lostPad = true;
		this.ben.lastDevice = "usb:2dc8:310a:XInput#0";
		this.ben.lostPad = true;

		assertSame(this.ben, PadOwners.whoLost(this.players, "usb:2dc8:310a:XInput#0", true));
	}

	@Test
	void anotherOfTheSameModelLeftOnTheTableIsNotTheirs() {
		this.ana.lastDevice = "usb:2dc8:310a:XInput#1";
		this.ana.lostPad = true;

		assertNull(PadOwners.whoLost(this.players, "usb:2dc8:310a:XInput#0", false));
	}

	@Test
	void aControllerTakenAwayDoesNotComeBackOnItsOwn() {
		this.ana.lastDevice = "pad-1";
		this.ana.lostPad = true;

		PadOwners.detach(this.ana);

		assertNull(PadOwners.whoLost(this.players, "pad-1", true));
	}

	@Test
	void itNeverGoesToTheHost() {
		this.host.lastDevice = "pad-1";

		assertNull(PadOwners.guestWaitingFor(List.of(this.host), "pad-1"));
	}
}
