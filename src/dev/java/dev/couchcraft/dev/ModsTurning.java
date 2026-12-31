package dev.couchcraft.dev;

import org.lwjgl.sdl.SDLGamepad;

/** The picture while the camera turns to the sides, next to the same one when it is still. */
final class ModsTurning extends Steps {
	private final VirtualPad host;
	private final VirtualPad pad;

	ModsTurning(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "columns all around", () -> {
			Arena.clear();
			for (int i = 0; i < 16; i++) {
				double angle = Math.PI * i / 8.0;
				int x = (int)Math.round(12.0 * Math.sin(angle));
				int z = (int)Math.round(12.0 * Math.cos(angle));
				Arena.fill(x, 0, z, x, 7, z, i % 2 == 0 ? "red_concrete" : "white_concrete");
			}

			Arena.teleport(0, 0.5, 0.0, 0.5, 0.5, 2.0, 12.5);
			Arena.teleport(1, 1.5, 0.0, 0.5, 1.5, 2.0, 12.5);
		});
		this.capture(2_500L, "turning-still");
		this.at(100L, "both turn", () -> this.turn(1.0F));
		this.capture(500L, "turning-1");
		this.capture(150L, "turning-2");
		this.at(100L, "and stop", () -> this.turn(0.0F));
		this.capture(1_000L, "turning-stopped");
	}

	private void turn(final float tilt) {
		this.host.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, tilt);
		this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX, tilt);
	}
}
