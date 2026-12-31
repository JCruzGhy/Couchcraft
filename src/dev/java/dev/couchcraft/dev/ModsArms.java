package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.List;
import org.lwjgl.sdl.SDLGamepad;

/** With animated players: the arm that each sees of their own while they swim, and when they come up and float. It has to be seen in the captures. */
final class ModsArms extends Steps {
	private final List<VirtualPad> pads;

	ModsArms(final VirtualPad host, final VirtualPad pad) {
		this.pads = List.of(host, pad);
	}

	@Override
	void write() {
		this.at(100L, "a canal for each, far from the other", () -> {
			Arena.clear();
			Harness.command("clear @a");
			Harness.command("gamemode survival @a");
			for (int x : new int[]{-15, 10}) {
				Arena.fill(x, -6, -20, x + 4, -1, 12, "glass");
				Arena.fill(x + 1, -5, -19, x + 3, -1, 11, "water");
			}

			Arena.teleport(0, -12.5, -3.0, -17.5, -12.5, -1.4, 20.5);
			Arena.teleport(1, 12.5, -3.0, -17.5, 12.5, -1.4, 20.5);
		});
		this.at(1_500L, "they swim", () -> this.swim(true));
		this.many("arms-swimming", 4);
		this.at(0L, "and go up", () -> this.pads.forEach(pad -> pad.button(PadButton.A, true)));
		this.many("arms-floating", 16);
		this.at(0L, "they stop", () -> {
			this.pads.forEach(pad -> pad.button(PadButton.A, false));
			this.swim(false);
		});
		this.at(100L, "back", () -> {
			Harness.command("gamemode creative @a");
			Arena.clear();
		});
	}

	private void swim(final boolean forward) {
		this.pads.forEach(pad -> {
			pad.button(PadButton.L3, forward);
			pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, forward ? -1.0F : 0.0F);
		});
	}

	/** It only happens in some frames. */
	private void many(final String name, final int count) {
		for (int i = 1; i <= count; i++) {
			this.capture(200L, String.format("%s-%02d", name, i));
		}
	}
}
