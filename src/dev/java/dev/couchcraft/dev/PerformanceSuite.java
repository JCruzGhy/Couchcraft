package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.lwjgl.sdl.SDLGamepad;

/**
 * What two players notice when they play: a crowd of creatures that move, and new terrain while they fly over it, together and each on
 * their own way. Always the same, in a new world, to compare before and after a change. Nothing else should be running.
 */
final class PerformanceSuite extends Suite {
	private static final int LEFT_Y = SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY;
	private static final List<String> ANIMALS = List.of("cow", "pig", "sheep", "chicken", "horse", "wolf", "villager", "rabbit");
	private static final int CREATURES = 120;
	private static final long MEASURED_MILLIS = 12_000L;
	private static final int HEIGHT = 140;
	/** Where nobody has been in this world. To the north, because to the south there is only sea. */
	private static final int FAR = 5_000;
	/** Out of sight of where they flew together, over the same land. */
	private static final int APART = 800;
	private static final int EAST = -90;
	private static final int WEST = 90;

	private final Map<String, Steps> parts = new LinkedHashMap<>();
	private final VirtualPad padA = new VirtualPad("Virtual Pad A");
	private final VirtualPad padB = new VirtualPad("Virtual Pad B");

	PerformanceSuite() {
		this.parts.put("creatures", new Creatures());
		this.parts.put("flying", new Flying());
	}

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		this.at(500L, "world rules", Arena::prepareWorld);
		this.at(1_500L, "build the arena", Arena::build);
		this.join(this.padB);
		this.padForHost(this.padA);
		this.includeChosen(this.parts);
	}

	private static void send(final int slot, final int z, final int yaw) {
		Harness.command("execute in minecraft:overworld run tp " + Players.name(slot) + " 0 " + HEIGHT + " " + z + " " + yaw + " 15");
	}

	/** A crowd that both have watched since it came, and then as one who has been away finds it. */
	private static final class Creatures extends Steps {
		@Override
		void write() {
			this.at(100L, "both to their viewpoints, among creatures", () -> {
				Arena.toViewpoint(0);
				Arena.toViewpoint(1);
				for (int i = 0; i < CREATURES; i++) {
					Arena.summon(ANIMALS.get(i % ANIMALS.size()), i % 12 * 3 - 17, 0, i / 12 * 3 - 15, "PersistenceRequired:1b,Silent:1b");
				}
			});
			this.at(1_000L, "wait for the arena", () -> Harness.holdUntilStable("the arena", 60_000L));
			this.measure(1_000L, "2p-creatures", MEASURED_MILLIS);
			this.capture(100L, "f01-creatures");
			this.at(100L, "P2 goes away", () -> send(1, -FAR, EAST));
			this.at(3_000L, "P2 comes back", () -> Arena.toViewpoint(1));
			this.at(1_000L, "wait for the arena again", () -> Harness.holdUntilStable("the arena again", 60_000L));
			this.measure(1_000L, "2p-creatures-found", MEASURED_MILLIS);
		}
	}

	private final class Flying extends Steps {
		@Override
		void write() {
			this.at(100L, "both can fly", () -> Harness.command("gamemode spectator @a"));
			this.fly("2p-flying-together", "f02-together", -FAR, EAST, EAST);
			this.fly("2p-flying-apart", "f03-apart", -FAR - APART, EAST, WEST);
		}

		/** With the stick forward, over terrain that is being made. */
		private void fly(final String name, final String capture, final int z, final int yawA, final int yawB) {
			this.at(500L, "both to a new place", () -> {
				send(0, z, yawA);
				send(1, z, yawB);
			});
			this.at(500L, "wait for it", () -> Harness.holdUntilStable(name, 60_000L));
			this.at(100L, "both fly", () -> this.goForward(true));
			this.measure(500L, name, MEASURED_MILLIS);
			this.capture(0L, capture);
			this.at(100L, "both stop", () -> this.goForward(false));
		}

		/** Sprinting, which in the air is twice as fast. */
		private void goForward(final boolean on) {
			for (VirtualPad pad : List.of(PerformanceSuite.this.padA, PerformanceSuite.this.padB)) {
				pad.axis(LEFT_Y, on ? -1.0F : 0.0F);
				pad.button(PadButton.L3, on);
			}
		}
	}
}
