package dev.couchcraft.context;

import java.util.UUID;

/** Players for tests, with no engines: those need a running game. */
final class PlayerContexts {
	private PlayerContexts() {
	}

	static PlayerContext player(final int slot) {
		return new PlayerContext(slot, "P" + (slot + 1), new UUID(0L, slot), null, null, null, null, null, null);
	}
}
