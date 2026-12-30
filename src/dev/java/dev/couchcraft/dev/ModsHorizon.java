package dev.couchcraft.dev;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.Level;

/** Both players high up, together and then far from each other, for the mods that draw what is far away. */
final class ModsHorizon extends Steps {
	private static final long TRAVEL_TIMEOUT_MILLIS = 60_000L;
	/** With Radiante it is not Distant Horizons who draws it, so there is no asking how much is ready. */
	private static final long TRACED_HORIZON_MILLIS = 40_000L;
	/** Distant Horizons makes the terrain of a new place little by little, and here it makes that of two. */
	private static final long HORIZON_TIMEOUT_MILLIS = 180_000L;
	private static final double MOST_OF_IT = 0.9;
	private static final int HEIGHT = 180;
	/** Where nobody has been in this world, and too far from the other one to share anything. */
	private static final int[] FAR = {20_000, -20_000};

	@Override
	void write() {
		this.at(100L, "both can fly", () -> Harness.command("gamemode spectator @a"));
		this.at(100L, "both to the same new place, back to back", () -> {
			send(0, "minecraft:overworld", FAR[0], 180);
			send(1, "minecraft:overworld", FAR[0], 0);
		});
		this.at(500L, "wait for them", () -> Harness.holdUntilStable("both far", TRAVEL_TIMEOUT_MILLIS));
		this.at(3_000L, "P2 leaves for another, with everything half done", () -> send(1, "minecraft:overworld", FAR[1], 0));
		this.look("horizon-far-apart", MOST_OF_IT);
		this.at(100L, "P2 to the End", () -> send(1, "minecraft:the_end", 0, 0));
		// There is little to see around the island.
		this.look("horizon-p2-in-the-end", 0.0);
		this.at(100L, "check who is there", () -> {
			Players.checkDimension(0, Level.OVERWORLD);
			Players.checkDimension(1, Level.END);
		});
		this.at(100L, "both come back", () -> {
			Harness.command("gamemode creative @a");
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "wait for them", () -> Harness.holdUntilStable("both back", TRAVEL_TIMEOUT_MILLIS));
	}

	private static void send(final int slot, final String dimension, final int x, final int yaw) {
		Harness.command("execute in " + dimension + " run tp " + Players.name(slot) + " " + x + " " + HEIGHT + " 0 " + yaw + " 10");
	}

	/** @param least how much P2 has to see, as in {@link FarTerrain#ready} */
	private void look(final String name, final double least) {
		this.at(500L, "wait for " + name, () -> Harness.holdUntilStable(name, TRAVEL_TIMEOUT_MILLIS));
		if (FabricLoader.getInstance().isModLoaded("radiante")) {
			this.at(TRACED_HORIZON_MILLIS, "time for what is far away", () -> { });
		} else if (FabricLoader.getInstance().isModLoaded("distanthorizons")) {
			this.at(100L, "wait for what is far away", () -> Harness.holdUntil(name + ": a horizon for each", HORIZON_TIMEOUT_MILLIS, () ->
				FarTerrain.ready(0) > MOST_OF_IT && FarTerrain.ready(1) > least));
			this.at(100L, "check it", () -> Checks.check(
				name, FarTerrain.ready(0) > MOST_OF_IT && FarTerrain.ready(1) > least, String.format("P1 has %.2f of it, P2 %.2f", FarTerrain.ready(0), FarTerrain.ready(1))
			));
			this.at(0L, "check no block lost its color", () -> Checks.check(name + "-colors", FarTerrain.withoutColor().isEmpty(), "without color: " + FarTerrain.withoutColor()));
		}

		this.measure(100L, name, 3_000L);
		this.capture(100L, name);
	}
}
