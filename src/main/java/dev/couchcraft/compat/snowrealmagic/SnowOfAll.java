package dev.couchcraft.compat.snowrealmagic;

import dev.couchcraft.context.PlayerContext;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import org.jspecify.annotations.Nullable;

/**
 * The snow on the leaves that each player has around, by chunk. The terrain is made on other threads, which don't know who it is for, so it
 * takes the snow from whoever has it. Nobody notices: only the Overworld has leaves with snow, and there it is the same for everybody.
 */
public final class SnowOfAll<T> {
	private final Map<PlayerContext, Map<Long, T>> ofEach = new WeakHashMap<>();
	private volatile List<Map<Long, T>> all = List.of();

	/** On the render thread. {@code snow} goes on changing inside. */
	public void add(final PlayerContext player, final Map<Long, T> snow) {
		if (this.ofEach.put(player, snow) != snow) {
			this.all = List.copyOf(this.ofEach.values());
		}
	}

	/** From any thread. */
	public @Nullable T in(final Object chunk) {
		return this.all.stream().map(snow -> snow.get(chunk)).filter(Objects::nonNull).findFirst().orElse(null);
	}
}
