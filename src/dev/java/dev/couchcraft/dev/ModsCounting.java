package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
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
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * How many structures of each kind there are in a square of 2,000 blocks, in {@code COUNT} lines, without making the terrain: with several mods
 * that add them, there may be one on every hill.
 */
final class ModsCounting extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final long COUNT_TIMEOUT_MILLIS = 120_000L;
	/** From the middle of the world to each side: 62 chunks are almost 1,000 blocks. */
	private static final int CHUNKS = 62;

	private final AtomicReference<Map<String, Integer>> counted = new AtomicReference<>();

	@Override
	void write() {
		this.at(100L, "count the structures", () -> {
			ServerLevel level = Minecraft.getInstance().getSingleplayerServer().getLevel(Level.OVERWORLD);
			// Not on the thread of the server: the game doesn't make them there either.
			Util.backgroundExecutor().execute(() -> this.counted.set(count(level)));
			Harness.holdUntil("counted", COUNT_TIMEOUT_MILLIS, () -> this.counted.get() != null);
		});
		this.at(0L, "say how many", () -> {
			this.counted.get().forEach((name, count) -> LOGGER.info("[Couchcraft/dev] COUNT {} {}", count, name));
			check("counting", !this.counted.get().isEmpty(), this.counted.get().values().stream().mapToInt(Integer::intValue).sum() + " structures");
		});
	}

	private static Map<String, Integer> count(final ServerLevel level) {
		Map<String, Integer> found = new TreeMap<>();
		ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
		for (Holder<StructureSet> set : state.possibleStructureSets()) {
			for (int x = -CHUNKS; x <= CHUNKS; x++) {
				for (int z = -CHUNKS; z <= CHUNKS; z++) {
					if (set.value().placement().isStructureChunk(state, x, z)) {
						StructureStart start = startOf(set.value(), level, state, new ChunkPos(x, z));
						if (start != null) {
							found.merge(nameOf(level, start.getStructure()), 1, Integer::sum);
						}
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

	private static String nameOf(final ServerLevel level, final Structure structure) {
		return level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(structure).toString();
	}
}
