package dev.couchcraft.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GuestLoginsTest {
	private static final GameProfile ANA = new GameProfile(new UUID(0L, 1L), "Ana");
	private static final UUID ANOTHER_ANA = new UUID(0L, 2L);

	@BeforeEach
	void anaJoins() {
		GuestLogins.add(ANA);
	}

	@AfterEach
	void anaLeaves() {
		GuestLogins.remove("Ana");
	}

	@Test
	void namesIgnoreCaseLikeTheServer() {
		assertEquals(ANA, GuestLogins.of("ANA"));
	}

	/** Guests may get command permissions: a LAN player with the same name must not. */
	@Test
	void someoneElseWithTheNameOfAGuestIsNotAGuest() {
		assertTrue(GuestLogins.contains(ANA.id()));
		assertFalse(GuestLogins.contains(ANOTHER_ANA));
	}

	@Test
	void whoLeavesIsNoLongerAGuest() {
		GuestLogins.remove("Ana");

		assertFalse(GuestLogins.contains(ANA.id()));
		assertNull(GuestLogins.of("Ana"));
	}
}
