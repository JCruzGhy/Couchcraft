package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class GuestStageTest {
	@Test
	void theHostIsPlayingFromTheStart() {
		assertEquals(GuestStage.PLAYING, PlayerContexts.player(0).stage());
	}

	@Test
	void aGuestStartsByChoosing() {
		PlayerContext guest = PlayerContexts.player(1);
		assertTrue(guest.isChoosing());
		guest.advanceTo(GuestStage.CONNECTING);
		assertFalse(guest.isChoosing());
	}

	@ParameterizedTest
	@EnumSource(value = GuestStage.class, names = {"CONNECTING", "PLAYING"})
	void aGuestCanLeaveAtAnyMoment(final GuestStage stage) {
		PlayerContext guest = PlayerContexts.player(1);
		guest.advanceTo(stage);
		guest.advanceTo(GuestStage.GONE);
		assertTrue(guest.isGone());
	}

	@Test
	void someoneWhoLeftNeverComesBack() {
		PlayerContext guest = PlayerContexts.player(1);
		guest.advanceTo(GuestStage.GONE);
		assertThrows(IllegalStateException.class, () -> guest.advanceTo(GuestStage.PLAYING));
	}
}
