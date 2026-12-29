package dev.couchcraft.input;

/** Makes a button that is held down act again and again, like the keys of a keyboard. */
final class ButtonRepeat {
	static final long DELAY_MILLIS = 350L;
	static final long INTERVAL_MILLIS = 90L;

	/** Only a press starts it: a button that was already down when a menu opened does nothing there. */
	private boolean repeating;
	private long nextAt;

	boolean acts(final boolean pressed, final boolean held, final long now) {
		if (pressed) {
			this.repeating = true;
			this.nextAt = now + DELAY_MILLIS;
			return true;
		}

		this.repeating &= held;
		if (!this.repeating || now < this.nextAt) {
			return false;
		}

		this.nextAt = now + INTERVAL_MILLIS;
		return true;
	}

	void stop() {
		this.repeating = false;
	}
}
