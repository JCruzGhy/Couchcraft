package dev.couchcraft.context;

import org.jspecify.annotations.Nullable;

/** What someone taking a controller means for whoever has it. P1 always has the keyboard and mouse; a guest has nothing else. */
public enum PadChange {
	/** It is already theirs. */
	CURRENT,
	FREE,
	/** The two swap. */
	SWAP,
	/** P1 gives it up, and goes on without one. */
	HOST_TO_KEYBOARD,
	/** A guest would have nothing to play with, so it can't be done. */
	LEAVES_OUT;

	/**
	 * @param hasOne whether {@code player} has a controller to give in return
	 * @param holder who has the one they want, or null if it is free
	 */
	static PadChange of(final PlayerContext player, final boolean hasOne, final @Nullable PlayerContext holder) {
		if (holder == null) {
			return FREE;
		}

		if (holder == player) {
			return CURRENT;
		}

		if (hasOne) {
			return SWAP;
		}

		return holder.primary ? HOST_TO_KEYBOARD : LEAVES_OUT;
	}
}
