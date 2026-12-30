package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.sdl.SDLGamepad;

/** Sails and Airships: P2 takes the helm of a ship and sails away, and P1 stays on land. */
final class ModsSailing extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;
	private static final long BOARD_TIMEOUT_MILLIS = 15_000L;

	private final VirtualPad pad;
	private final Walk p1 = new Walk(0);
	private final Walk p2 = new Walk(1);

	ModsSailing(final VirtualPad pad) {
		this.pad = pad;
	}

	@Override
	void write() {
		this.at(100L, "a lake with a ship", () -> {
			Arena.clear();
			Arena.fill(-22, -3, -22, 22, -3, 22, "stone");
			Arena.fill(-20, -2, -20, 20, -1, 20, "water");
			Arena.fill(-1, -1, -14, 1, -1, -8, "oak_planks");
			Arena.fill(0, 0, -12, 0, 5, -12, "oak_log");
			for (int sail = 0; sail < 12; sail++) {
				set(sail % 3 - 1, 2 + sail / 3, -11, "magicdrive:sail");
			}

			set(0, 0, -9, "magicdrive:magic_drive[facing=south]");
			Arena.teleport(0, -21.5, 0.0, -10.5, 0.5, 1.0, -10.5);
			Arena.teleport(1, 0.5, 0.0, -9.6, 0.5, 0.5, -8.5);
		});
		this.at(1_000L, "P2 takes the helm", () -> this.pad.trigger(LEFT_TRIGGER, true));
		this.at(100L, "P2 takes the helm (released)", () -> {
			this.pad.trigger(LEFT_TRIGGER, false);
			Harness.holdUntil("P2 at the helm", BOARD_TIMEOUT_MILLIS, () -> Players.get(1).player().isPassenger());
		});
		this.capture(1_000L, "sailing-helm");
		this.at(100L, "remember where they are", () -> {
			this.p1.start();
			this.p2.start();
		});
		this.push(100L, this.pad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY, -1.0F, 4_000L, "P2 sails forward");
		this.capture(0L, "sailing");
		this.at(100L, "check only P2 went", () -> check(
			"sailing-only-p2", this.p2.blocks() > 2.0 && this.p1.blocks() < 0.1, String.format("P1 went %.2f blocks, P2 %.2f", this.p1.blocks(), this.p2.blocks())
		));
		this.tap(500L, this.pad, PadButton.R3, "P2 leaves the helm");
		this.at(1_000L, "check P2 can walk again", () -> check("sailing-ashore", !Players.get(1).player().isPassenger(), "P2 at " + position()));
		this.tap(100L, this.pad, PadButton.R3, "P2 stands up");
		this.at(500L, "the lake goes", () -> {
			Harness.command("kill @e[type=!minecraft:player,distance=..200]");
			ModsSuite.toTheirPlaces(1.0);
			Arena.clear();
		});
	}

	private static Vec3 position() {
		return Players.get(1).player().position();
	}

	private static void set(final int x, final int y, final int z, final String block) {
		Harness.command(String.format("setblock %d %d %d %s", Arena.at(x, y, z).getX(), Arena.at(x, y, z).getY(), Arena.at(x, y, z).getZ(), block));
	}
}
