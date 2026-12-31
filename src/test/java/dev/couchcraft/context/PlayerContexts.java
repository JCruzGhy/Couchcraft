package dev.couchcraft.context;

/** Players for tests, with no engines: those need a running game. */
public final class PlayerContexts {
	private PlayerContexts() {
	}

	public static PlayerContext player(final int slot) {
		return new PlayerContext(slot, null, null, null, null, null, null);
	}
}
