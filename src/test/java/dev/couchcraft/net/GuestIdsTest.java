package dev.couchcraft.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GuestIdsTest {
	private static final UUID ANA = new UUID(0L, 1L);
	private static final UUID ANOTHER_ANA = new UUID(0L, 2L);

	@BeforeEach
	void anaJoins() {
		GuestIds.add("Ana", ANA);
	}

	@AfterEach
	void anaLeaves() {
		GuestIds.remove("Ana");
	}

	@Test
	void namesIgnoreCaseLikeTheServer() {
		assertEquals(ANA, GuestIds.of("ANA"));
	}

	/** Guests may get command permissions: a LAN player with the same name must not. */
	@Test
	void someoneElseWithTheNameOfAGuestIsNotAGuest() {
		assertTrue(GuestIds.contains(ANA));
		assertFalse(GuestIds.contains(ANOTHER_ANA));
	}

	@Test
	void whoLeavesIsNoLongerAGuest() {
		GuestIds.remove("Ana");

		assertFalse(GuestIds.contains(ANA));
		assertNull(GuestIds.of("Ana"));
	}
}
