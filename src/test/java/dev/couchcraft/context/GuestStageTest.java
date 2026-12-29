package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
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
	@EnumSource(value = GuestStage.class, names = {"WAITING", "CONNECTING", "PLAYING"})
	void aGuestCanLeaveAtAnyMoment(final GuestStage stage) {
		PlayerContext guest = PlayerContexts.player(1);
		guest.advanceTo(stage);
		guest.advanceTo(GuestStage.GONE);
		assertTrue(guest.isGone());
	}

	@Test
	void guestsComeInOneAtATime() {
		PlayerContext ana = PlayerContexts.player(1);
		PlayerContext ben = PlayerContexts.player(2);
		List<PlayerContext> players = List.of(PlayerContexts.player(0), ana, ben);
		assertTrue(Guests.nextIn(players).isEmpty());

		ana.advanceTo(GuestStage.WAITING);
		ben.advanceTo(GuestStage.WAITING);
		assertSame(ana, Guests.nextIn(players).orElseThrow());

		ana.advanceTo(GuestStage.CONNECTING);
		assertTrue(Guests.nextIn(players).isEmpty());

		ana.advanceTo(GuestStage.PLAYING);
		assertSame(ben, Guests.nextIn(players).orElseThrow());
	}

	@Test
	void someoneWhoLeftNeverComesBack() {
		PlayerContext guest = PlayerContexts.player(1);
		guest.advanceTo(GuestStage.GONE);
		assertThrows(IllegalStateException.class, () -> guest.advanceTo(GuestStage.PLAYING));
	}
}
