package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

/**
 * Four players in the {@link Arena}. Each part starts and ends with everyone at their viewpoint, so {@code -PcouchParts} can choose
 * some of them. The last one leaves P1 alone.
 */
final class GameplaySuite extends Suite {
	private static final Logger LOGGER = LogUtils.getLogger();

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
		this.at(0L, "remember the video settings", GameplaySuite::restoreOptionsOnExit);
		this.at(500L, "world rules", Arena::prepareWorld);
		this.at(1_500L, "build the arena", Arena::build);
		this.at(2_500L, "P1 to their viewpoint", () -> Arena.toViewpoint(0));
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("1p arena", 60_000L));
		this.capture(1_000L, "g00-1p-arena");
		this.measure(200L, "1p-arena", 5_000L);
		this.joining();

		String chosen = System.getProperty("couchcraft.devParts");
		for (String name : chosen == null ? this.parts.keySet() : List.of(chosen.split(","))) {
			Steps part = this.parts.get(name);
			if (part == null) {
				throw new IllegalArgumentException("No part called " + name + ", only " + this.parts.keySet());
			}

			this.include(part);
		}
	}

	/** Each press waits for what it needs: with shaders the game can stall for seconds, and a press before the pad is seen is lost. */
	private void joining() {
		this.at(500L, "attach a pad", () -> {
			Players.skipGuides();
			this.pad.attach();
			Harness.holdUntil("pad connected", 30_000L, () -> !Gamepads.connected().isEmpty());
		});
		this.tap(500L, this.pad, PadButton.START, "it presses START");
		this.at(100L, "wait for the profiles", () ->
			Harness.holdUntil("P2's profile picker", 30_000L, () -> Couch.isSplit() && Players.get(1).gui.screen() != null));
		this.tap(500L, this.pad, PadButton.A, "it presses A (play as the suggested profile)");
		this.at(1_000L, "P3 joins without a pad", Players::addGuest);
		this.at(100L, "P4 joins without a pad", Players::addGuest);
		this.at(1_000L, "wait for four players", () -> Harness.holdUntil("4 players in the world", 90_000L, () -> Players.areIn(4)));
		this.at(500L, "everyone to their viewpoint", () -> {
			Arena.toViewpoints();
			Harness.command("effect give @e[type=minecraft:pig] minecraft:glowing infinite 0 true");
		});
		this.at(500L, "wait for a smooth frame rate", () -> Harness.holdUntilStable("4p arena", 90_000L));
		this.capture(2_000L, "g01-4p-arena");
		this.measure(200L, "4p-arena", 5_000L);
	}

	/** The game saves the settings this suite changes. Closing it, at the end or halfway, puts the file back. */
	private static void restoreOptionsOnExit() {
		Path file = Minecraft.getInstance().gameDirectory.toPath().resolve("options.txt");
		try {
			byte[] before = Files.readAllBytes(file);
			Runtime.getRuntime().addShutdownHook(new Thread(() -> {
				try {
					Files.write(file, before);
				} catch (IOException e) {
					LOGGER.warn("[Couchcraft/dev] Could not restore {}", file, e);
				}
			}, "couchcraft-dev-options"));
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft/dev] Could not read {}; the suite's video settings will stay", file, e);
		}
	}
}
