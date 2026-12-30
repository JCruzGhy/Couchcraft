package dev.couchcraft.profile;

import static dev.couchcraft.profile.PlayerColor.BLUE;
import static dev.couchcraft.profile.PlayerColor.GREEN;
import static dev.couchcraft.profile.PlayerColor.RED;
import static dev.couchcraft.profile.PlayerColor.YELLOW;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlayerColorTest {
	@Test
	void everyoneHasTheOneTheyWant() {
		assertEquals(List.of(RED, GREEN), PlayerColor.share(List.of(RED, GREEN)));
	}

	@Test
	void whoComesLaterWithTheSameOneGetsAnother() {
		assertEquals(List.of(YELLOW, BLUE, RED), PlayerColor.share(List.of(YELLOW, YELLOW, RED)));
	}

	/** They are still choosing who they are. */
	@Test
	void whoDoesNotMindNeverTakesOneThatSomebodyWants() {
		assertEquals(List.of(YELLOW, RED, BLUE), PlayerColor.share(Arrays.asList(YELLOW, null, BLUE)));
	}
}
