package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/**
 * Snow! Real Magic!: it snows on leaves, stairs, fences and slabs, and the snow of P1's leaves is still there when P2 goes to another dimension and
 * when they come back. That it looks right has to be seen in the captures.
 */
final class ModsSnow extends Steps {
	private static final long SNOW_TIMEOUT_MILLIS = 20_000L;
	private static final long TRAVEL_TIMEOUT_MILLIS = 60_000L;
	/** From one to eight. */
	private static final int DEEP = 6;
	/** A block of leaves over their heads, in sight of both. */
	private static final int LEAVES_X = 3;
	private static final int LEAVES_Y = 3;
	private static final int LEAVES_Z = 7;

	@Override
	void write() {
		this.at(100L, "leaves, stairs, fences and slabs, in a cold place", () -> {
			Arena.clear();
			BlockPos from = Arena.at(-22, -2, -22);
			BlockPos to = Arena.at(22, 24, 22);
			Harness.command(String.format("fillbiome %d %d %d %d %d %d minecraft:snowy_plains", from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ()));
			Arena.fill(LEAVES_X - 3, 1, LEAVES_Z - 1, LEAVES_X + 3, LEAVES_Y, LEAVES_Z + 1, "oak_leaves[persistent=true]");
			Arena.fill(-4, 0, 3, -3, 0, 3, "oak_stairs[facing=south]");
			Arena.fill(-1, 0, 4, 1, 0, 4, "oak_fence");
			Arena.fill(5, 0, 4, 7, 0, 4, "cobblestone_wall");
			Arena.fill(9, 0, 3, 11, 0, 3, "oak_slab");
			Harness.command("weather rain 1000000");
			Harness.command("gamerule random_tick_speed 1500");
			Arena.teleport(0, 0.5, 0.0, 0.5, LEAVES_X, 2.0, LEAVES_Z);
			Arena.teleport(1, 6.5, 0.0, 0.5, LEAVES_X, 2.0, LEAVES_Z);
		});
		this.at(1_000L, "snow on the leaves", ModsSnow::cover);
		this.at(100L, "wait for both to have it", () -> Harness.holdUntil("snow on the leaves of both", SNOW_TIMEOUT_MILLIS, () -> snow(0) >= DEEP && snow(1) >= DEEP));
		this.capture(6_000L, "snow-both");
		// While it snows, the server sends all the snow again now and then, and what was lost is back.
		this.at(100L, "it stops, and P2 goes to the Nether", () -> {
			Harness.command("weather clear");
			Harness.command("gamerule random_tick_speed 0");
			Harness.command("execute in minecraft:the_nether run tp " + Players.name(1) + " 0 100 0");
		});
		this.at(500L, "wait for P2", () -> Harness.holdUntilStable("P2 in the Nether", TRAVEL_TIMEOUT_MILLIS));
		// Something changes next to them, so the game draws them again.
		this.at(500L, "a block of gold in front of the leaves", () -> Arena.set(LEAVES_X, LEAVES_Y - 1, LEAVES_Z - 2, "gold_block"));
		this.capture(2_000L, "snow-p2-in-the-nether");
		this.at(0L, "check P1's leaves still have it", () -> check("snow-p1-keeps-it", snow(0) >= DEEP, "P1 has " + snow(0) + " of snow"));
		this.at(100L, "P2 comes back", () -> Arena.teleport(1, 6.5, 0.0, 0.5, LEAVES_X, 2.0, LEAVES_Z));
		this.at(500L, "wait for P2 again", () -> Harness.holdUntilStable("P2 back", TRAVEL_TIMEOUT_MILLIS));
		this.at(500L, "check both have it", () -> check("snow-both-have-it", snow(0) >= DEEP && snow(1) >= DEEP, "P1 has " + snow(0) + ", P2 " + snow(1)));
		this.capture(1_000L, "snow-p2-back");
		this.at(100L, "spring", () -> {
			Harness.command("gamerule random_tick_speed 3");
			Arena.clear();
			ModsSuite.toTheirPlaces(1.0);
		});
	}

	/** As if it had snowed for a long time. */
	private static void cover() {
		ServerLevel level = Minecraft.getInstance().getSingleplayerServer().overworld();
		level.getServer().execute(() -> IntStream.rangeClosed(-3, 3).forEach(x -> IntStream.rangeClosed(-1, 1).forEach(z -> {
			BlockPos leaves = Arena.at(LEAVES_X + x, LEAVES_Y, LEAVES_Z + z);
			InsideMods.call(InsideMods.type("snownee.snow.SnowAccumulation"), "set", level.getChunkAt(leaves), leaves, DEEP);
		})));
	}

	/** How much there is on a block of leaves, for whoever makes the terrain. */
	private static int snow(final int slot) {
		BlockPos leaves = Arena.at(LEAVES_X, LEAVES_Y, LEAVES_Z);
		int[] snow = new int[1];
		Players.as(slot, minecraft -> snow[0] = (int)InsideMods.call(
			InsideMods.type("snownee.snow.client.SnowyLeaves"), "snowLevelAt", leaves, Blocks.OAK_LEAVES.defaultBlockState()
		));
		return snow[0];
	}
}
