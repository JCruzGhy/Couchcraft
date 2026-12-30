package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.sdl.SDLGamepad;

/** Joy of Painting: both open their canvas at once, and only P2 paints. */
final class ModsPainting extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;

	private static final long REACH_TIMEOUT_MILLIS = 10_000L;
	/** Where the mod puts the canvas, in parts of the screen, and how many pixels from there will do. */
	private static final double CANVAS_X = 0.58;
	private static final double CANVAS_Y = 0.35;
	private static final double NEAR = 12.0;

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
		this.tap(100L, this.pad, PadButton.L3, "P2 lets the cursor go free: the canvas is not a button");
		this.at(100L, "P2 goes to the canvas", () -> Harness.holdUntil("the cursor on the canvas", REACH_TIMEOUT_MILLIS, this::isOnTheCanvas));
		this.at(200L, "P2 holds A", () -> this.pad.button(PadButton.A, true));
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
			Players.forEach(slot -> Players.openScreen(slot, null));
			Harness.command("clear @a");
		});
	}

	/** With the stick, as far as it takes. */
	private boolean isOnTheCanvas() {
		Screen screen = Players.get(1).gui.screen();
		double right = screen.width * CANVAS_X - Players.cursor(1).x();
		double down = screen.height * CANVAS_Y - Players.cursor(1).y();
		boolean there = Math.abs(right) < NEAR && Math.abs(down) < NEAR;
		this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX, there || Math.abs(right) < NEAR ? 0.0F : (float)Math.signum(right) * 0.6F);
		this.pad.axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, there || Math.abs(down) < NEAR ? 0.0F : (float)Math.signum(down) * 0.6F);
		return there;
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
