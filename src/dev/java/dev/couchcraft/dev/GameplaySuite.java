package dev.couchcraft.dev;

import dev.couchcraft.input.PadButton;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Four players in the {@link Arena}. Each part starts and ends with everyone at their viewpoint, so {@code -PcouchParts} can choose
 * some of them. The last one leaves P1 alone.
 */
final class GameplaySuite extends Suite {
	private final VirtualPad pad = new VirtualPad("Virtual Pad A");
	private final Map<String, Steps> parts = new LinkedHashMap<>();

	GameplaySuite() {
		this.parts.put("screens", new GameplayScreens());
		this.parts.put("views", new GameplayViews(this.pad));
		this.parts.put("blocks", new GameplayBlocks(this.pad));
		this.parts.put("dimensions", new GameplayDimensions());
		this.parts.put("options", new GameplayOptions());
		this.parts.put("stress", new GameplayStress());
		this.parts.put("leaving", new GameplayLeaving());
	}

	@Override
	boolean usesArena() {
		return true;
	}

	@Override
	void write() {
		this.at(0L, "remember the video settings", () -> KeptFiles.restoreOnExit("options.txt"));
		this.at(500L, "world rules", Arena::prepareWorld);
		this.at(1_500L, "build the arena", Arena::build);
		this.at(2_500L, "P1 to their viewpoint", () -> Arena.toViewpoint(0));
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("1p arena", 60_000L));
		this.capture(1_000L, "g00-1p-arena");
		this.measure(200L, "1p-arena", 5_000L);
		this.joining();
		this.includeChosen(this.parts);
	}

	/** Each press waits for what it needs: with shaders the game can stall for seconds, and a press before the pad is seen is lost. */
	private void joining() {
		this.at(500L, "everyone knows the controller", Players::skipGuides);
		this.openProfiles(this.pad);
		this.tap(500L, this.pad, PadButton.A, "it presses A (play as the suggested profile)");
		this.at(1_000L, "P3 joins without a pad", Players::addGuest);
		this.at(100L, "P4 joins without a pad", Players::addGuest);
		this.waitForPlayers(4);
		this.at(500L, "everyone to their viewpoint", () -> {
			Arena.toViewpoints();
			Harness.command("effect give @e[type=minecraft:pig] minecraft:glowing infinite 0 true");
		});
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("4p arena", 90_000L));
		this.capture(2_000L, "g01-4p-arena");
		this.measure(200L, "4p-arena", 5_000L);
	}
}
