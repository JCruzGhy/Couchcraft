package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * How much of each dimension belongs to the biomes of each mod, in {@code SHARE} lines, and to each biome, in {@code BIOME} ones, without
 * making the terrain. Two mods that change the same dimension may both open, and only one of them be seen. Then both go to the Nether and the End.
 */
final class ModsBiomes extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** From the middle to each side, in blocks. */
	private static final int FAR = 6_000;
	private static final int STEP = 100;
	/** Around the island of the dragon there is nothing for anybody. */
	private static final int OUTER_ISLANDS = 1_200;
	private static final int[] HEIGHTS = {40, 70, 100};
	/** To each side, in blocks. */
	private static final int LOOKED_AROUND = 64;

	private @Nullable CompletableFuture<BlockPos> place;

	@Override
	void write() {
		this.at(100L, "count the biomes", () -> {
			for (ResourceKey<Level> dimension : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
				count(Minecraft.getInstance().getSingleplayerServer().getLevel(dimension));
			}
		});
		this.at(100L, "both can fly", () -> Harness.command("gamemode spectator @a"));
		this.visit("nether", Level.NETHER, 300, 70);
		this.visit("end", Level.END, 2_000, 110);
	}

	/** Both look at the same place, back to back, which depends on the mods: to compare two sets of them, several times. */
	private void visit(final String name, final ResourceKey<Level> dimension, final int place, final int height) {
		this.at(100L, "both to the " + name, () -> {
			ServerLevel level = Minecraft.getInstance().getSingleplayerServer().getLevel(dimension);
			CompletableFuture<BlockPos> open = level.getServer().submit(() -> openPlace(level, new BlockPos(place, height, place)));
			Harness.holdUntil("somewhere open in the " + name, 60_000L, open::isDone);
			this.place = open;
		});
		this.at(100L, "both there", () -> Players.forEach(slot -> Harness.command(String.format(
			"execute in %s run tp %s %d %d %d %d 20", dimension.identifier(), Players.name(slot),
			this.place.join().getX(), this.place.join().getY(), this.place.join().getZ(), 180 * slot
		))));
		this.at(2_000L, "wait for it", () -> Harness.holdUntilStable("the " + name, 60_000L));
		this.measure(8_000L, "2p-" + name, 6_000L);
		this.capture(100L, "b-" + name);
		this.at(100L, "look for loose blocks", () -> {
			ServerLevel level = Minecraft.getInstance().getSingleplayerServer().getLevel(dimension);
			CompletableFuture<Void> looking = level.getServer().submit(() -> sayLooseBlocks(level, ChunkPos.containing(new BlockPos(place, height, place))));
			Harness.holdUntil("the loose blocks of the " + name, 60_000L, looking::isDone);
		});
	}

	/** From inside the rock, its caves look like blocks that float. */
	private static BlockPos openPlace(final ServerLevel level, final BlockPos from) {
		for (BlockPos place : BlockPos.withinManhattan(from, 60)) {
			if (place.getY() > 33 && BlockPos.betweenClosedStream(place.offset(-3, -3, -3), place.offset(3, 3, 3)).allMatch(level::isEmptyBlock)) {
				return place.immutable();
			}
		}

		return from;
	}

	/** Those with nothing but air around, by biome, in {@code LOOSE} lines: a few are normal, but not a whole cloud of them. */
	private static void sayLooseBlocks(final ServerLevel level, final ChunkPos middle) {
		Map<String, Integer> loose = new TreeMap<>();
		BlockPos.MutableBlockPos place = new BlockPos.MutableBlockPos();
		for (int x = middle.getMinBlockX() - LOOKED_AROUND; x < middle.getMinBlockX() + LOOKED_AROUND; x++) {
			for (int z = middle.getMinBlockZ() - LOOKED_AROUND; z < middle.getMinBlockZ() + LOOKED_AROUND; z++) {
				for (int y = 33; y < 120; y++) {
					BlockState block = level.getBlockState(place.set(x, y, z));
					if (block.isSolidRender() && Stream.of(Direction.values()).allMatch(side -> level.isEmptyBlock(place.relative(side)))) {
						loose.merge(level.getBiome(place).getRegisteredName() + " " + BuiltInRegistries.BLOCK.getKey(block.getBlock()), 1, Integer::sum);
					}
				}
			}
		}

		LOGGER.info("[Couchcraft/dev] LOOSE {} {} {}", level.dimension().identifier().getPath(), loose.values().stream().mapToInt(Integer::intValue).sum(), loose);
	}

	private static void count(final ServerLevel level) {
		BiomeSource source = level.getChunkSource().getGenerator().getBiomeSource();
		NoiseBiomeResolver biomes = source.createUncachedResolver(level.getChunkSource().getGeneratorState().randomState());
		Map<Identifier, Integer> found = new TreeMap<>();
		for (int x = -FAR; x <= FAR; x += STEP) {
			for (int z = -FAR; z <= FAR; z += STEP) {
				if (level.dimension() == Level.END && Math.hypot(x, z) < OUTER_ISLANDS) {
					continue;
				}

				for (int y : HEIGHTS) {
					Holder<Biome> biome = biomes.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
					found.merge(biome.unwrapKey().orElseThrow().identifier(), 1, Integer::sum);
				}
			}
		}

		String name = level.dimension().identifier().getPath();
		say("SHARE " + name, found, Identifier::getNamespace);
		say("BIOME " + name, found, Identifier::toString);
		check("biomes-" + name, !found.isEmpty(), found.size() + " biomes, from " + source.getClass().getSimpleName());
	}

	private static void say(final String line, final Map<Identifier, Integer> found, final Function<Identifier, String> group) {
		double all = found.values().stream().mapToInt(Integer::intValue).sum();
		found.entrySet().stream()
			.collect(Collectors.groupingBy(entry -> group.apply(entry.getKey()), TreeMap::new, Collectors.summingInt(Map.Entry::getValue)))
			.forEach((who, count) -> LOGGER.info("[Couchcraft/dev] {} {} {}", line, String.format("%.1f%%", 100.0 * count / all), who));
	}
}
