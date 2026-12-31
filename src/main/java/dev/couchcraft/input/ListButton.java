package dev.couchcraft.input;

import java.util.function.BooleanSupplier;

/** The button of the list of players. Held down it shows it, as a key would, and with a tap it opens the keys of other mods. */
final class ListButton {
	/** More than a tap. */
	static final long HOLD_MILLIS = 250L;
	private static final long NOT_DOWN = -1L;

	private long downSince = NOT_DOWN;
	private boolean showing;

	enum Act {
		NOTHING,
		SHOW_LIST,
		HIDE_LIST,
		OPEN_KEYS
	}

	/** @param hasKeys whether there are any. If not, the list doesn't have to wait */
	Act update(final boolean pressed, final boolean held, final BooleanSupplier hasKeys, final long now) {
		if (pressed) {
			this.downSince = now;
		}

		if (this.downSince == NOT_DOWN) {
			return Act.NOTHING;
		}

		if (!held) {
			boolean wasShowing = this.showing;
			this.stop();
			return wasShowing ? Act.HIDE_LIST : hasKeys.getAsBoolean() ? Act.OPEN_KEYS : Act.NOTHING;
		}

		if (!this.showing && (now - this.downSince >= HOLD_MILLIS || !hasKeys.getAsBoolean())) {
			this.showing = true;
			return Act.SHOW_LIST;
		}

		return Act.NOTHING;
	}

	/** Whatever is held now no longer counts. */
	void stop() {
		this.downSince = NOT_DOWN;
		this.showing = false;
	}
}
