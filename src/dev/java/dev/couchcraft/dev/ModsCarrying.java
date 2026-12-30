package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import java.util.stream.IntStream;
import net.minecraft.world.level.block.Blocks;
import org.lwjgl.sdl.SDLGamepad;

/** Carry On: P2 crouches, picks a chest up with everything in it and puts it down again. Its key is the one of crouching. */
final class ModsCarrying extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final int CHEST_X = 7;

	private final VirtualPad pad;

	ModsCarrying(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a chest for P2, with nothing in their hands", () -> {
			Arena.clear();
			Harness.command("clear @a");
			Arena.set(CHEST_X, 0, 2, "chest");
			Arena.putInChest(CHEST_X, 0, 2, "diamond 3");
			ModsSuite.toTheirPlaces(0.4);
		});
		this.tap(700L, this.pad, PadButton.R3, "P2 crouches");
		this.use(300L, "P2 picks it up");
		this.at(700L, "check it's gone", () -> check("carrying-up", !isThere(), "a chest there: " + isThere()));
		this.capture(100L, "carrying");
		this.tap(100L, this.pad, PadButton.R3, "P2 stands up");
		this.use(500L, "P2 puts it down");
		this.at(1_000L, "check it's back", () -> check("carrying-down", isThere(), "a chest there: " + isThere()));
		this.at(100L, "it goes", Arena::clear);
	}

	private void use(final long delay, final String label) {
		this.at(delay, label, () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, label + " (released)", () -> this.pad.trigger(LEFT_TRIGGER, false));
	}

	/** Or a little farther: without the chest in front, that is where they are looking. */
	private static boolean isThere() {
		return IntStream.rangeClosed(2, 5).anyMatch(z -> Players.get(1).player().level().getBlockState(Arena.at(CHEST_X, 0, z)).is(Blocks.CHEST));
	}
}
