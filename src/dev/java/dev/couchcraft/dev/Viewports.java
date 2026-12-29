package dev.couchcraft.dev;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Viewport;
import java.util.ArrayList;
import java.util.List;

/** The viewports at one moment, to check who has them after players move. */
final class Viewports {
	private final List<Viewport> before = new ArrayList<>();

	void remember() {
		this.before.clear();
		Couch.contexts().forEach(player -> this.before.add(player.viewport()));
	}

	/** Slot {@code slot} must now have the viewport that slot {@code from} had when {@link #remember} ran. */
	void check(final String name, final int slot, final int from) {
		Viewport now = Players.get(slot).viewport();
		Viewport expected = this.before.get(from);
		Checks.check(name, now.equals(expected), Players.tag(slot) + " at " + now + " (expected " + Players.tag(from) + "'s " + expected + ")");
	}
}
