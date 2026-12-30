package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.sdl.SDLGamepad;

/** Joy of Painting: both open their canvas at once, and only P2 paints. */
final class ModsPainting extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;

	private final VirtualPad host;
	private final VirtualPad pad;

	ModsPainting(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a canvas and a palette for each", () -> {
			Arena.clear();
			Harness.command("item replace entity @a weapon.mainhand with xercapaint:item_canvas");
			Harness.command("item replace entity @a weapon.offhand with xercapaint:item_palette[xercapaint:palette_basic_colors=[B;1b,1b,1b,1b,1b,1b,1b,1b,1b,1b,1b,1b,1b,1b,1b,1b]]");
			ModsSuite.toTheirPlaces(6.0);
		});
		this.at(500L, "both open it", () -> this.pullBoth(true));
		this.at(100L, "both open it (released)", () -> this.pullBoth(false));
		this.at(300L, "check each has their own", () -> {
			Screen p1 = Players.get(0).gui.screen();
			Screen p2 = Players.get(1).gui.screen();
			check("painting-open", p1 != null && p2 != null && p1 != p2, "P1 " + p1 + ", P2 " + p2);
		});
		this.at(100L, "P2 holds A", () -> this.pad.button(PadButton.A, true));
		this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, 0.6F, 250L, "P2 draws a line");
		this.push(50L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, 0.6F, 250L, "and another one down");
		this.at(100L, "P2 lets go of A", () -> this.pad.button(PadButton.A, false));
		this.capture(300L, "painting");
		this.tap(200L, this.pad, PadButton.B, "P2 closes it");
		this.at(500L, "check only P2's closed", () -> check(
			"painting-p2-closes", Players.get(0).gui.screen() != null && Players.get(1).gui.screen() == null,
			"P1 " + Players.get(0).gui.screen() + ", P2 " + Players.get(1).gui.screen()
		));
		this.at(100L, "check only P2 painted", () -> check(
			"painting-only-p2", isPainted(1) && !isPainted(0), "P1 " + isPainted(0) + ", P2 " + isPainted(1)
		));
		this.at(100L, "P1 closes theirs", () -> {
			Players.openScreen(0, null);
			Harness.command("clear @a");
		});
	}

	private void pullBoth(final boolean pulled) {
		this.host.trigger(LEFT_TRIGGER, pulled);
		this.pad.trigger(LEFT_TRIGGER, pulled);
	}

	/** A canvas has no picture until somebody paints on it. */
	private static boolean isPainted(final int slot) {
		return Players.get(slot).player().getMainHandItem().getComponents().stream().anyMatch(component -> component.type().toString().equals("xercapaint:canvas_pixels"));
	}
}
