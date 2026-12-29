package dev.couchcraft.context;

import static dev.couchcraft.context.PlayerContexts.player;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SwapScreensTest {
	private final PlayerContext p1 = player(0);
	private final PlayerContext p2 = player(1);
	private final PlayerContext p3 = player(2);
	private final PlayerContext p4 = player(3);

	private List<PlayerContext> byScreen() {
		List<PlayerContext> order = new ArrayList<>(List.of(this.p1, this.p2, this.p3, this.p4));
		order.sort(ScreenLayout.ORDER);
		return order;
	}

	@Test
	void leavingBeforeConfirmationDoesNotMoveAnyone() {
		Couch.add(this.p1);
		Couch.add(this.p2);
		Couch.add(this.p3);
		try {
			Couch.remove(this.p3);
			ScreenLayout.move(this.p3, 0);
			ScreenLayout.move(this.p1, 2);
			assertEquals(List.of(this.p1, this.p2), ScreenLayout.players());
		} finally {
			Couch.remove(this.p2);
			Couch.remove(this.p1);
		}
	}

	@Test
	void onlyTheTwoPlayersMove() {
		ScreenLayout.swap(this.byScreen(), 0, 2);

		assertEquals(List.of(this.p3, this.p2, this.p1, this.p4), this.byScreen());
	}

	@Test
	void swappingBackRestoresTheOrder() {
		ScreenLayout.swap(this.byScreen(), 0, 3);
		ScreenLayout.swap(this.byScreen(), 3, 0);

		assertEquals(List.of(this.p1, this.p2, this.p3, this.p4), this.byScreen());
	}

	/** P3 leaves and someone else joins in that slot, which another player had moved to. */
	@Test
	void playersWithTheSameOrderCanSwap() {
		this.p2.screenOrder = 2;
		this.p3.screenOrder = 2;

		ScreenLayout.swap(this.byScreen(), 1, 2);

		assertEquals(List.of(this.p1, this.p3, this.p2, this.p4), this.byScreen());
	}
}
