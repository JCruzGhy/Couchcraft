package dev.couchcraft.context;

import org.jspecify.annotations.Nullable;

/**
 * Who is live while the packets that have arrived are handled. A guest gets hundreds in a row, and changing player for each of them costs, above
 * all with many mods. So a guest stays live until a packet for somebody else, or until there are no more. Game thread only.
 */
public final class PacketTurns {
	private static @Nullable Turn<PlayerContext> turn;

	private PacketTurns() {
	}

	/** @param packets handles them all. One of them can make the game go on for a while, and handle more inside */
	public static void during(final Runnable packets) {
		Turn<PlayerContext> outer = turn;
		Turn<PlayerContext> inner = new Turn<>(guest -> Couch.enter(guest)::close);
		turn = inner;
		try {
			packets.run();
		} finally {
			inner.end();
			turn = outer;
		}
	}

	public static void asGuest(final PlayerContext guest, final Runnable packet) {
		if (turn == null) {
			try (Couch.Scope ignored = Couch.enter(guest)) {
				packet.run();
			}

			return;
		}

		turn.of(guest, packet);
		if (guest.isGone()) {
			// It was the one that takes them out.
			turn.end();
		}
	}

	/** Before a packet that is not for a guest. */
	public static void end() {
		if (turn != null) {
			turn.end();
		}
	}
}
