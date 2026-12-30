package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.sdl.SDLGamepad;

/** Hands-On Delight: both lean over a pot of their own at once, and P2 goes on when P1 leaves. */
final class ModsCooking extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	/** The camera flies there first. */
	private static final long LEAN_MILLIS = 2_000L;

	private final VirtualPad host;
	private final VirtualPad pad;
	private final Screen[] opened = new Screen[2];

	ModsCooking(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a pot on the fire for each, and something to cook", () -> {
			Arena.clear();
			for (int x : new int[]{0, 7}) {
				Arena.set(x, 0, 2, "campfire[lit=true]");
				Harness.command(String.format("setblock %d %d %d farmersdelight:cooking_pot", Arena.at(x, 1, 2).getX(), Arena.at(x, 1, 2).getY(), Arena.at(x, 1, 2).getZ()));
			}

			Harness.command("clear @a");
			Harness.command("item replace entity @a hotbar.1 with minecraft:carrot 8");
			Harness.command("item replace entity @a hotbar.2 with minecraft:potato 8");
			ModsSuite.toTheirPlaces(1.3);
		});
		this.at(1_000L, "both use it", () -> this.pullBoth(true));
		this.at(100L, "both use it (released)", () -> this.pullBoth(false));
		this.at(LEAN_MILLIS, "check each has their own", () -> {
			this.opened[0] = Players.get(0).gui.screen();
			this.opened[1] = Players.get(1).gui.screen();
			check("cooking-both", this.opened[0] != null && this.opened[1] != null && this.opened[0] != this.opened[1], "P1 " + this.opened[0] + ", P2 " + this.opened[1]);
		});
		this.capture(100L, "cooking-both");
		this.tap(200L, this.host, PadButton.B, "P1 leaves the pot");
		this.at(LEAN_MILLIS, "check only P1 left", () -> check(
			"cooking-p1-leaves", Players.get(0).gui.screen() == null && Players.get(1).gui.screen() == this.opened[1],
			"P1 " + Players.get(0).gui.screen() + ", P2 " + Players.get(1).gui.screen()
		));
		this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, 0.7F, 400L, "P2 points somewhere else");
		this.capture(300L, "cooking-p2");
		this.tap(200L, this.pad, PadButton.B, "P2 leaves theirs");
		this.at(LEAN_MILLIS, "check P2 left", () -> Players.checkNoScreen("cooking-p2-leaves", 1));
		this.capture(100L, "cooking-after");
		this.at(100L, "nobody has anything", () -> {
			Players.forEach(slot -> Players.openScreen(slot, null));
			Harness.command("clear @a");
			Arena.clear();
		});
	}

	private void pullBoth(final boolean pulled) {
		this.host.trigger(LEFT_TRIGGER, pulled);
		this.pad.trigger(LEFT_TRIGGER, pulled);
	}
}
