package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * How many structures of each kind there are in a square around the middle of the world, in {@code COUNT} lines, without making the terrain:
 * with several mods that add them, there may be one on every hill. {@code CROSS} lines say which are in each other's way, and {@code NEAREST}
 * ones how far the next one is from anywhere, on average.
 */
final class ModsCounting extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final long COUNT_TIMEOUT_MILLIS = 300_000L;
	/** The side of the square, in blocks. */
	private static final int SIDE = Integer.getInteger("couchcraft.devCountSide", 2_000);
	/** Between the points from where the nearest one is looked for. */
	private static final int STEP = 100;
	private static final Pattern PLACE_WITH_PEOPLE = Pattern.compile("village|town|tavern|city|hamlet");

	private @Nullable CompletableFuture<List<Found>> counting;

	record Found(String name, BoundingBox box) {
		private String mod() {
			return this.name.substring(0, this.name.indexOf(':'));
		}

		double distanceTo(final int x, final int z) {
			BlockPos center = this.box.getCenter();
			return Math.hypot(center.getX() - x, center.getZ() - z);
		}
	}

	@Override
	void write() {
		this.at(100L, "count the structures", () -> {
			ServerLevel level = Minecraft.getInstance().getSingleplayerServer().getLevel(Level.OVERWORLD);
			this.counting = count(level, SIDE, set -> true);
			Harness.holdUntil("counted", COUNT_TIMEOUT_MILLIS, this.counting::isDone);
		});
		this.at(0L, "say how many", () -> {
			List<Found> found = this.counting.join();
			sayHowMany(found);
			List<String> crossing = crossing(found);
			byName(crossing).forEach((pair, count) -> LOGGER.info("[Couchcraft/dev] CROSS {} {}", count, pair));
			sayNearest("place with people", found, one -> PLACE_WITH_PEOPLE.matcher(one.name).find());
			for (String mod : byName(found.stream().map(Found::mod).toList()).keySet()) {
				sayNearest(mod, found, one -> one.mod().equals(mod));
			}

			check("counting", !found.isEmpty(), found.size() + " structures in " + SIDE + " blocks, " + crossing.size() + " pairs in each other's way");
		});
	}

	static void sayHowMany(final List<Found> found) {
		byName(found.stream().map(Found::name).toList()).forEach((name, count) -> LOGGER.info("[Couchcraft/dev] COUNT {} {}", count, name));
	}

	private static Map<String, Long> byName(final List<String> names) {
		return names.stream().collect(Collectors.groupingBy(name -> name, TreeMap::new, Collectors.counting()));
	}

	/** Two whose boxes cross. It doesn't always show: the corners of a box may be empty. */
	private static List<String> crossing(final List<Found> found) {
		List<String> pairs = new ArrayList<>();
		for (int i = 0; i < found.size(); i++) {
			for (int j = i + 1; j < found.size(); j++) {
				Found one = found.get(i);
				Found other = found.get(j);
				if (one.box.intersects(other.box)) {
					pairs.add(one.name.compareTo(other.name) < 0 ? one.name + " + " + other.name : other.name + " + " + one.name);
				}
			}
		}

		return pairs;
	}

	private static void sayNearest(final String what, final List<Found> found, final Predicate<Found> which) {
		List<Found> those = found.stream().filter(which).toList();
		double total = 0.0;
		int points = 0;
		for (int x = -SIDE / 2; x <= SIDE / 2; x += STEP) {
			for (int z = -SIDE / 2; z <= SIDE / 2; z += STEP) {
				int fromX = x;
				int fromZ = z;
				total += those.stream().mapToDouble(one -> one.distanceTo(fromX, fromZ)).min().orElse(SIDE);
				points++;
			}
		}

		LOGGER.info("[Couchcraft/dev] NEAREST {} blocks to one of {} {}", Math.round(total / points), those.size(), what);
	}

	/** Each set on a thread of its own, and not on that of the server: the game doesn't make them there either. */
	static CompletableFuture<List<Found>> count(final ServerLevel level, final int side, final Predicate<Holder<StructureSet>> which) {
		ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
		return Util.sequence(
			state.possibleStructureSets().stream()
				.filter(which)
				.map(set -> CompletableFuture.supplyAsync(() -> inSet(set, level, state, side / 2 / 16), Util.backgroundExecutor()))
				.toList()
		).thenApply(sets -> sets.stream().flatMap(List::stream).toList());
	}

	private static List<Found> inSet(final Holder<StructureSet> set, final ServerLevel level, final ChunkGeneratorStructureState state, final int chunks) {
		List<Found> found = new ArrayList<>();
		for (int x = -chunks; x <= chunks; x++) {
			for (int z = -chunks; z <= chunks; z++) {
				if (set.value().placement().isStructureChunk(state, x, z)) {
					StructureStart start = startOf(set.value(), level, state, new ChunkPos(x, z));
					if (start != null) {
						found.add(new Found(nameOf(level, start), start.getBoundingBox()));
					}
				}
			}
		}

		return found;
	}

	private static @Nullable StructureStart startOf(final StructureSet set, final ServerLevel level, final ChunkGeneratorStructureState state, final ChunkPos chunk) {
		ChunkGenerator generator = level.getChunkSource().getGenerator();
		Climate.Sampler climate = state.randomState().createClimateSampler(SamplerContext.builder().enableCaches().build());
		return set.tryGenerateStartInChunk(generator, level.registryAccess(), state, chunk, level, level.getStructureTemplateManager(), level.dimension(), climate);
	}

	private static String nameOf(final ServerLevel level, final StructureStart start) {
		return level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(start.getStructure()).toString();
	}
}
