package dev.couchcraft;

import java.util.Map;
import java.util.function.Function;

/**
 * Things that are loaded the first time somebody asks for them, from several threads.
 * <p>
 * {@link java.util.concurrent.ConcurrentHashMap#computeIfAbsent} doesn't let one be loaded in the middle of loading another. Minecraft keeps the
 * buildings of its structures there, and a building of an older version is converted by several threads: the one that waits helps with
 * whatever there is, which can be a chunk that needs another building. That closed the game, also for a single player.
 */
public final class LoadedOnce {
	private LoadedOnce() {
	}

	/** Two threads may load the same thing at once. Then the first one stays, and both get it. */
	public static <K, V> V get(final Map<K, V> loaded, final K key, final Function<? super K, ? extends V> load) {
		V known = loaded.get(key);
		if (known != null) {
			return known;
		}

		V value = load.apply(key);
		V first = loaded.putIfAbsent(key, value);
		return first == null ? value : first;
	}
}
