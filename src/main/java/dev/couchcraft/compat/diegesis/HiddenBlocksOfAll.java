package dev.couchcraft.compat.diegesis;

import dev.couchcraft.context.PlayerContext;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The blocks that some player sees drawn in another way, or not at all, because they are cooking there. The terrain is made on other threads,
 * which don't know who it is for, so it leaves out those of everybody.
 */
public final class HiddenBlocksOfAll {
	private final Map<PlayerContext, LongOpenHashSet> ofEach = new WeakHashMap<>();
	private volatile LongOpenHashSet all = new LongOpenHashSet();

	/** On the render thread. {@code blocks} never changes inside: the mod makes another one each time. */
	public void change(final PlayerContext player, final LongOpenHashSet blocks) {
		if (this.ofEach.put(player, blocks) != blocks) {
			LongOpenHashSet everyones = new LongOpenHashSet();
			this.ofEach.values().forEach(everyones::addAll);
			this.all = everyones;
		}
	}

	public boolean contains(final long block) {
		LongOpenHashSet blocks = this.all;
		return !blocks.isEmpty() && blocks.contains(block);
	}
}
