package dev.couchcraft.dev;

import dev.couchcraft.dev.RadianteControl.Tracer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/**
 * What ray tracing costs and how still it looks, always in the same places: one player, two together, and two apart. It measures more than
 * it checks, to compare one version of Radiante with another. Needs Radiante and Fabric API in {@code run/automated/mods/}.
 */
final class RadianteSuite extends Suite {
	/** The first time, the graphics card's driver compiles its shaders. */
	private static final long SHADERS_TIMEOUT_MILLIS = 300_000L;
	private static final long MEASURED_MILLIS = 5_000L;
	/** What is left of a new world to load while the script is already playing. */
	private static final long LOADING_MILLIS = 12_000L;
	/** So that the light and the brightness of the picture settle. */
	private static final long SETTLING_MILLIS = 3_000L;
	/** Far enough to share no terrain. */
	private static final int FAR = 3_000;

	private final Map<String, Steps> parts = new LinkedHashMap<>();

	RadianteSuite() {
		for (Tracer tracer : Tracer.values()) {
			this.parts.put(tracer.name().toLowerCase(Locale.ROOT), new Measures(tracer));
		}

		this.parts.put("alone", new Alone());
		this.parts.put("rain", new Rain());
		this.parts.put("switching", new Switching());
		this.parts.put("room", new Room());
		this.parts.put("overlay", new Overlay());
		this.parts.put("trees", new Trees(Tracer.FLUX));
		this.parts.put("trees_dlss", new Trees(Tracer.FLUX_DLSS));
	}

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		if (!FabricLoader.getInstance().isModLoaded("radiante")) {
			this.at(500L, "nothing to measure", () -> Checks.check("radiante-ready", false, "needs Radiante and Fabric API in run/automated/mods"));
			return;
		}

		this.at(500L, "world rules", Arena::prepareWorld);
		// They would fade in and out over the part of the picture that is measured.
		this.at(100L, "no messages from the commands", () -> Harness.command("gamerule send_command_feedback false"));
		this.includeChosen(this.parts);
	}

	/** Whether one player still has what they had, for longer and once the world around has loaded. */
	private static final class Alone extends Steps {
		@Override
		void write() {
			this.at(100L, "draw with Flux", () -> RadianteControl.choose(Tracer.FLUX));
			this.at(100L, "build the arena", Arena::build);
			this.at(500L, "P1 to their viewpoint", () -> Arena.toViewpoint(0));
			this.at(500L, "wait for the shaders", () -> Harness.holdUntil("alone drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(Tracer.FLUX)));
			this.measure(LOADING_MILLIS, "alone", 2L * MEASURED_MILLIS);
			this.capture(100L, "alone");
		}
	}

	/** The ground gets wet little by little while it rains, for both. Only the captures say whether it does. */
	private static final class Rain extends Steps {
		private static final long SOAKING_MILLIS = 30_000L;

		@Override
		void write() {
			this.at(100L, "draw with Flux", () -> RadianteControl.choose(Tracer.FLUX));
			this.at(100L, "an empty arena", Arena::clear);
			// Before P2: if they come in with terrain still being built, Radiante never says again that it has finished.
			this.at(500L, "wait for the shaders", () -> Harness.holdUntil("rain drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(Tracer.FLUX)));
			this.at(100L, "P2 joins", Players::addGuest);
			this.waitForPlayers(2);
			this.at(500L, "both look at the floor", () -> {
				Measures.toTheFloor(0, 0);
				Measures.toTheFloor(1, 7);
			});
			this.capture(SETTLING_MILLIS, "rain-dry");
			this.at(100L, "it rains", () -> Harness.command("weather rain"));
			this.capture(SOAKING_MILLIS, "rain-wet");
			this.at(100L, "it stops", () -> Harness.command("weather clear"));
		}
	}

	/** What P1 changes in Radiante's settings while somebody else is playing goes for both, and nobody ends up with a black screen. */
	private static final class Switching extends Steps {
		@Override
		void write() {
			this.at(100L, "draw with Flux", () -> RadianteControl.choose(Tracer.FLUX));
			this.at(100L, "build the arena", Arena::build);
			this.at(100L, "P2 joins", Players::addGuest);
			this.waitForPlayers(2);
			this.at(500L, "both to their viewpoints", () -> {
				Arena.toViewpoint(0);
				Arena.toViewpoint(1);
			});
			this.look("switching-flux", Tracer.FLUX);
			this.at(100L, "draw with PT", () -> RadianteControl.choose(Tracer.PT));
			this.look("switching-pt", Tracer.PT);
			this.at(100L, "back to Flux", () -> RadianteControl.choose(Tracer.FLUX));
			this.look("switching-flux-again", Tracer.FLUX);
			this.at(100L, "without ray tracing", RadianteControl::toggle);
			this.capture(SETTLING_MILLIS, "switching-off");
			this.at(100L, "with it again", RadianteControl::toggle);
			this.look("switching-on", Tracer.FLUX);
		}

		private void look(final String name, final Tracer tracer) {
			this.at(500L, "wait for " + name, () -> Harness.holdUntil(name + " drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(tracer)));
			this.capture(SETTLING_MILLIS, name);
		}
	}

	/** Indoors, where most light has bounced and little of it is found at a time: by day through a window, and at night with a lantern. */
	private static final class Room extends Steps {
		private static final long CHAT_FADES_MILLIS = 10_000L;

		@Override
		void write() {
			this.at(100L, "draw with Flux", () -> RadianteControl.choose(Tracer.FLUX));
			this.at(100L, "an empty arena", Arena::clear);
			this.at(100L, "a room with a window", () -> {
				Arena.fill(-6, 0, -20, 13, 5, -3, "white_terracotta");
				Arena.fill(-5, 0, -19, 12, 4, -4, "air");
				Arena.fill(-6, 1, -12, -6, 2, -10, "air");
			});
			this.at(100L, "P2 joins", Players::addGuest);
			this.waitForPlayers(2);
			this.at(CHAT_FADES_MILLIS, "the chat is gone", () -> { });
			this.stillAndTurned("room-day");
			this.at(100L, "night, and a lantern", () -> {
				Harness.command("time set 18000");
				Arena.set(4, 0, -7, "lantern");
			});
			this.stillAndTurned("room-night");
		}

		private void stillAndTurned(final String name) {
			this.at(500L, "both look at the floor", () -> {
				Measures.toTheFloor(0, 0);
				Measures.toTheFloor(1, 7);
			});
			this.at(500L, "wait for " + name, () -> Harness.holdUntil(name + " drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(Tracer.FLUX)));
			this.at(SETTLING_MILLIS, "measure how still it is", () -> {
				Noise.begin(name);
				Harness.holdUntil("the frames of " + name, 60_000L, Noise::isDone);
			});
			this.capture(100L, name);
			// A wall that had not been seen until now has no earlier pictures to be cleaned with.
			this.at(100L, "both turn round", () -> {
				Arena.teleport(0, 0.5, 0.0, -5.5, 0.5, 5.0, -19.0);
				Arena.teleport(1, 7.5, 0.0, -5.5, 7.5, 5.0, -19.0);
			});
			this.at(150L, "measure how it settles", () -> {
				Noise.begin(name + "-turned");
				Harness.holdUntil("the frames of " + name + " turned", 60_000L, Noise::isDone);
			});
			this.capture(100L, name + "-turned");
		}
	}

	/**
	 * How far everything is, for what other mods draw in the world: it has to stay behind the walls of the traced one. In a box always at the
	 * same height and place, so the numbers of two games can be compared to the last bit.
	 */
	private static final class Overlay extends Steps {
		@Override
		void write() {
			this.at(100L, "draw with Flux", () -> RadianteControl.choose(Tracer.FLUX));
			this.at(100L, "P2 joins", Players::addGuest);
			this.waitForPlayers(2);
			this.at(500L, "a closed box, with a wall and a gap in it", () -> {
				inOverworld("fill -20 199 -20 20 210 20 smooth_stone");
				inOverworld("fill -19 200 -19 19 209 19 air");
				inOverworld("fill -3 200 -6 9 203 -6 stone_bricks");
				inOverworld("fill 2 200 -6 3 202 -6 air");
				inOverworld("tp " + Players.name(0) + " 0.5 200 -15.5 0 10");
				inOverworld("tp " + Players.name(1) + " 7.5 200 -15.5 0 10");
			});
			this.at(500L, "wait for the shaders", () -> Harness.holdUntil("overlay drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(Tracer.FLUX)));
			this.at(LOADING_MILLIS, "how far everything is", () -> Depth.request("overlay"));
			this.capture(SETTLING_MILLIS, "overlay");
		}

		private static void inOverworld(final String command) {
			Harness.command("execute in minecraft:overworld run " + command);
		}
	}

	/** Leaves that sway, near and far: over the trees, and in their shade with bright ground beyond. Always the same two places. */
	private static final class Trees extends Steps {
		private static final String OVER_THEM = "6.5 82 8.5";
		private static final String UNDER_THEM = "-9.5 69 -0.5";
		private final Tracer tracer;

		private Trees(final Tracer tracer) {
			this.tracer = tracer;
		}

		@Override
		void write() {
			this.at(100L, "draw with " + this.tracer, () -> RadianteControl.choose(this.tracer));
			this.at(100L, "P2 joins", Players::addGuest);
			this.waitForPlayers(2);
			this.look("trees-1", 0, 180);
			this.look("trees-2", 90, 0);
		}

		private void look(final String name, final int yaw1, final int yaw2) {
			this.at(500L, "look round", () -> {
				Harness.command("execute in minecraft:overworld run tp " + Players.name(0) + " " + OVER_THEM + " " + yaw1 + " 5");
				Harness.command("execute in minecraft:overworld run tp " + Players.name(1) + " " + UNDER_THEM + " " + yaw2 + " 5");
			});
			this.at(500L, "wait for " + name, () -> Harness.holdUntil(name + " drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(this.tracer)));
			this.at(LOADING_MILLIS, "measure how still it is", () -> {
				Noise.begin(name);
				Harness.holdUntil("the frames of " + name, 60_000L, Noise::isDone);
			});
			this.capture(100L, name);
		}
	}

	/** Everything, with one way of tracing. */
	private static final class Measures extends Steps {
		private final Tracer tracer;

		private Measures(final Tracer tracer) {
			this.tracer = tracer;
		}

		@Override
		void write() {
			this.at(100L, "draw with " + this.tracer, () -> RadianteControl.choose(this.tracer));
			this.at(100L, "an empty arena", Arena::clear);
			this.at(100L, "P1 looks at the floor", () -> toTheFloor(0, 0));
			this.still("1p-floor");
			this.at(100L, "build the arena", Arena::build);
			this.at(500L, "P1 to their viewpoint", () -> Arena.toViewpoint(0));
			this.frameRate("1p-arena");

			this.at(100L, "P2 joins", Players::addGuest);
			this.waitForPlayers(2);
			this.at(500L, "P2 to their viewpoint", () -> Arena.toViewpoint(1));
			this.frameRate("2p-arena");

			this.at(100L, "an empty arena", Arena::clear);
			this.at(100L, "both look at the floor", () -> {
				toTheFloor(0, 0);
				toTheFloor(1, 7);
			});
			this.still("2p-floor");
			this.at(100L, "P2 takes a torch", () -> Harness.command("item replace entity " + Players.name(1) + " weapon.mainhand with minecraft:torch"));
			this.still("2p-floor-torch");
			this.at(100L, "P2 drops it", () -> Harness.command("clear " + Players.name(1)));

			this.at(100L, "P2 far away", () -> toTheFloor(1, FAR));
			// The arena is not at the same height in every world, and this was a cave in one and a forest in another.
			this.at(3_000L, "a floor there too, with nothing on it", () -> {
				Arena.fill(FAR - 22, 0, -22, FAR + 22, 24, 22, "air");
				Arena.fill(FAR - 22, -2, -22, FAR + 22, -1, 22, "smooth_stone");
			});
			this.still("2p-apart");
			this.frameRate("2p-apart");
			this.at(100L, "P2 to the Nether", () -> {
				Harness.command("execute in minecraft:the_nether run fill -6 60 -6 6 66 6 minecraft:air");
				Harness.command("execute in minecraft:the_nether run fill -6 59 -6 6 59 6 minecraft:smooth_stone");
				Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0.5 60 -5.5 0 20");
			});
			this.still("2p-nether");
		}

		/** Side by side when there are two, both looking south. */
		private static void toTheFloor(final int slot, final int x) {
			Arena.teleport(slot, x + 0.5, 0.0, -15.5, x + 0.5, 0.0, -10.0);
		}

		private void settle(final String name) {
			this.at(500L, "wait for " + name, () -> Harness.holdUntil(name + " drawn", SHADERS_TIMEOUT_MILLIS, () -> RadianteControl.isDrawing(this.tracer)));
			this.at(SETTLING_MILLIS, name + " has settled", () -> { });
		}

		private String named(final String name) {
			return this.tracer.name().toLowerCase(Locale.ROOT) + "-" + name;
		}

		private void still(final String name) {
			this.settle(name);
			this.at(100L, "measure how still it is", () -> {
				Noise.begin(this.named(name));
				Harness.holdUntil("the frames of " + name, 60_000L, Noise::isDone);
			});
			this.capture(100L, this.named(name));
		}

		private void frameRate(final String name) {
			this.settle(name);
			this.measure(100L, this.named(name), MEASURED_MILLIS);
			this.capture(100L, this.named(name));
		}
	}
}
