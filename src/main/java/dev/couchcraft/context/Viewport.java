package dev.couchcraft.context;

/** A player's rectangle on the window, in framebuffer pixels with a top-left origin. */
public record Viewport(int x, int y, int width, int height) {
	/** How wide it is for each pixel of height. */
	public double aspect() {
		return (double)this.width / this.height;
	}
}
