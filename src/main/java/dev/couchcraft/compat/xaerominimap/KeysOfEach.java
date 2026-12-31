package dev.couchcraft.compat.xaerominimap;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Who has a key of the minimap down. The mod remembers it once, so the one that P2 pressed was let go of in the turn of P1, on P1's map: P2's
 * stayed large for good.
 */
public final class KeysOfEach {
	private final Set<PlayerContext> pressedBy = Collections.newSetFromMap(new WeakHashMap<>());

	public boolean isPressed() {
		return this.pressedBy.contains(Couch.current());
	}

	public void setPressed(final boolean pressed) {
		if (pressed) {
			this.pressedBy.add(Couch.current());
		} else {
			this.pressedBy.remove(Couch.current());
		}
	}
}
