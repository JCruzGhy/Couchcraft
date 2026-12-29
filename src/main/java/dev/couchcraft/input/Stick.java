package dev.couchcraft.input;

/** How far a stick is tilted: from -1 to 1, right and down. */
record Stick(float x, float y) {
	static final Stick CENTERED = new Stick(0.0F, 0.0F);

	/** Whether someone is holding it, and not just the drift of an old one. */
	boolean isTilted() {
		return Math.abs(this.x) > 0.25F || Math.abs(this.y) > 0.25F;
	}
}
