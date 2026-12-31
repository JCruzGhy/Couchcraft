package dev.couchcraft.context;

import java.util.function.Function;
import org.jspecify.annotations.Nullable;

/** Several things in a row, each for a player. Whoever has two that follow each other is made live once for both. */
final class Turn<P> {
	private final Function<P, Runnable> begin;
	private @Nullable P player;
	private @Nullable Runnable end;

	/** @param begin makes a player live, and gives what puts back who was before */
	Turn(final Function<P, Runnable> begin) {
		this.begin = begin;
	}

	void of(final P next, final Runnable action) {
		if (next != this.player) {
			this.end();
			this.end = this.begin.apply(next);
			this.player = next;
		}

		action.run();
	}

	void end() {
		Runnable last = this.end;
		this.end = null;
		this.player = null;
		if (last != null) {
			last.run();
		}
	}
}
