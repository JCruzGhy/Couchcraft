package dev.couchcraft.sound;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.jspecify.annotations.Nullable;

/**
 * Tells the copies of a sound apart from the same sound played again. Each player hears a sound once, so a second one for
 * the same player is new, and one for a player who hasn't heard it yet is a copy.
 */
final class SoundCopies {
	/** Copies arrive with each player's packets, up to a couple of ticks apart. */
	private static final long WINDOW_MILLIS = 120L;
	private final List<Played> recent = new ArrayList<>();

	private record Played(SoundKey key, SoundInstance instance, long since, Set<Integer> heardBy) {
	}

	/**
	 * The sound that {@code instance} is a copy of, or null if it is new.
	 *
	 * @param player the slot of the player whose world plays it
	 */
	@Nullable SoundInstance originalOf(final SoundInstance instance, final SoundKey key, final int player, final long now) {
		this.forgetOld(now);
		for (Played played : this.recent) {
			if (played.key.equals(key) && played.heardBy.add(player)) {
				return played.instance;
			}
		}

		this.recent.add(new Played(key, instance, now, new HashSet<>(Set.of(player))));
		return null;
	}

	/** Not only when another sound plays: some of these keep the whole world of whoever has just left. */
	void forgetOld(final long now) {
		this.recent.removeIf(played -> now - played.since >= WINDOW_MILLIS);
	}

	boolean isEmpty() {
		return this.recent.isEmpty();
	}
}
