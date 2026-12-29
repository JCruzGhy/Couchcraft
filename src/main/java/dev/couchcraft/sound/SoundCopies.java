package dev.couchcraft.sound;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tells the copies of a sound apart from the same sound played again. Each player hears a sound once, so a second one for
 * the same player is new, and one for a player who hasn't heard it yet is a copy.
 */
final class SoundCopies {
	/** Copies arrive with each player's packets, up to a couple of ticks apart. */
	private static final long WINDOW_MILLIS = 120L;
	private final List<Played> recent = new ArrayList<>();

	private record Played(SoundKey key, long since, Set<Integer> heardBy) {
	}

	/** @param player the slot of the player whose world plays the sound */
	boolean isCopy(final SoundKey key, final int player, final long now) {
		this.recent.removeIf(played -> now - played.since >= WINDOW_MILLIS);
		for (Played played : this.recent) {
			if (played.key.equals(key) && played.heardBy.add(player)) {
				return true;
			}
		}

		this.recent.add(new Played(key, now, new HashSet<>(Set.of(player))));
		return false;
	}
}
