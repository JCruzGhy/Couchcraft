package dev.couchcraft.dev;

import java.util.List;

/** Serene Seasons: both see the land around them change with the season. That it does has to be seen in the captures. */
final class ModsSeasons extends Steps {
	private static final int HEIGHT = 110;

	@Override
	void write() {
		this.at(100L, "both over the land, apart", () -> {
			Harness.command("gamemode spectator @a");
			Harness.command("execute in minecraft:overworld run tp " + Players.name(0) + " 150 " + HEIGHT + " 150 0 35");
			Harness.command("execute in minecraft:overworld run tp " + Players.name(1) + " -150 " + HEIGHT + " -150 180 35");
		});
		this.at(500L, "wait for them", () -> Harness.holdUntilStable("both over the land", 60_000L));
		for (String season : List.of("mid_summer", "mid_autumn", "mid_winter")) {
			this.at(100L, "it is " + season, () -> Harness.command("season set " + season));
			this.at(1_000L, "wait for the terrain", () -> Harness.holdUntilStable(season, 60_000L));
			this.capture(2_000L, "season-" + season);
		}

		this.at(100L, "both come back", () -> {
			Harness.command("gamemode creative @a");
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "wait for them", () -> Harness.holdUntilStable("both back", 60_000L));
	}
}
