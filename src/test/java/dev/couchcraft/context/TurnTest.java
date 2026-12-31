package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TurnTest {
	private final List<String> done = new ArrayList<>();
	private final Turn<String> turn = new Turn<>(player -> {
		this.done.add("+" + player);
		return () -> this.done.add("-" + player);
	});

	@Test
	void whoHasSeveralInARowIsMadeLiveOnce() {
		this.handle("P2");
		this.handle("P2");
		this.handle("P3");
		this.handle("P2");
		this.turn.end();
		assertEquals(List.of("+P2", "P2", "P2", "-P2", "+P3", "P3", "-P3", "+P2", "P2", "-P2"), this.done);
	}

	@Test
	void nobodyIsLeftLiveAtTheEnd() {
		this.handle("P2");
		this.turn.end();
		this.turn.end();
		assertEquals(List.of("+P2", "P2", "-P2"), this.done);
	}

	@Test
	void aPacketThatFailsDoesNotLeaveItsPlayerLive() {
		assertThrows(IllegalStateException.class, () -> this.turn.of("P2", () -> {
			throw new IllegalStateException("a broken packet");
		}));
		this.turn.end();
		assertEquals(List.of("+P2", "-P2"), this.done);
	}

	private void handle(final String player) {
		this.turn.of(player, () -> this.done.add(player));
	}
}
