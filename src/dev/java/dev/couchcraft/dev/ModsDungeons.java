package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.dev.ModsCounting.Found;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Both go to some structures of When Dungeons Arise, the way the world made them: arriving, which is when the terrain is made, looking at them
 * from two sides, and inside, before and after their enemies come. {@code -PcouchVisit} says which ones. They are far apart, so they are looked for in a bigger square than the
 * {@linkplain ModsCounting counting} part does, and {@code COUNT} lines say how many there are.
 */
final class ModsDungeons extends Steps {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final List<String> VISITED = List.of(System.getProperty("couchcraft.devVisit", "keep_kayra,shiraz_palace,mechanical_nest").split(","));
	private static final String MOD = "dungeons_arise";
	/** Of the square, in blocks. */
	private static final int SIDE = 20_000;
	/** As their maps say, in what the structures are spaced by. */
	private static final int MAP_RADIUS = 130;
	private static final long SEARCH_TIMEOUT_MILLIS = 300_000L;
	private static final long ARRIVAL_TIMEOUT_MILLIS = 120_000L;
	private static final long MEASURED_MILLIS = 5_000L;
	/** What is far away is still being drawn for the first time. */
	private static final long SETTLING_MILLIS = 8_000L;
	/** Long enough for each spawner to have worked once or twice. */
	private static final long ENEMIES_MILLIS = 30_000L;

	private @Nullable CompletableFuture<List<Found>> search;

	@Override
	void write() {
		this.at(100L, "look for the structures", () -> {
			this.search = ModsCounting.count(Minecraft.getInstance().getSingleplayerServer().overworld(), SIDE, ModsDungeons::isTheirs);
			Harness.holdUntil("found", SEARCH_TIMEOUT_MILLIS, this.search::isDone);
		});
		this.at(0L, "say how many", () -> ModsCounting.sayHowMany(this.search.join()));
		VISITED.forEach(this::buyItsMap);
		this.at(100L, "both can fly through walls, and there are enemies", () -> {
			Harness.command("gamemode spectator @a");
			Harness.command("difficulty hard");
		});
		VISITED.forEach(this::visit);
	}

	private static boolean isTheirs(final Holder<StructureSet> set) {
		return set.value().structures().stream().anyMatch(entry -> entry.structure().is(key -> key.identifier().getNamespace().equals(MOD)));
	}

	/** Cartographers sell some, and the game looks for the place on the thread of the server: everything stops meanwhile. */
	private void buyItsMap(final String name) {
		TagKey<Structure> onMaps = TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(MOD, "explorer_maps/" + name));
		this.at(100L, "look for " + name + " as a map does", () -> {
			ServerLevel level = Minecraft.getInstance().getSingleplayerServer().overworld();
			CompletableFuture<@Nullable BlockPos> map = level.getServer().submit(() -> {
				long start = Util.getMillis();
				BlockPos place = level.findNearestMapStructure(onMaps, BlockPos.ZERO, MAP_RADIUS, true);
				LOGGER.info("[Couchcraft/dev] MAP {} at {} after {} ms", name, place, Util.getMillis() - start);
				return place;
			});
			Harness.holdUntil("the map to " + name, SEARCH_TIMEOUT_MILLIS, map::isDone);
		});
	}

	private void visit(final String name) {
		this.at(100L, "both to " + name, () -> {
			Found found = this.find(name);
			check("there-is-" + name, found != null, found == null ? "none so near" : found.name() + " at " + found.box());
			FrameTimes.begin("arriving-" + name);
			this.look(name, 0.9, -1);
		});
		this.at(1_000L, "wait for it", () -> Harness.holdUntil(name + " is there", ARRIVAL_TIMEOUT_MILLIS, () -> this.isThere(name)));
		this.at(0L, "measured", FrameTimes::end);
		this.at(100L, "wait for the terrain", () -> Harness.holdUntilStable(name, ARRIVAL_TIMEOUT_MILLIS));
		this.at(SETTLING_MILLIS, "what it has", () -> this.sayWhatItHas(name));
		this.measure(1_000L, "outside-" + name, MEASURED_MILLIS);
		this.capture(100L, "d-" + name + "-outside");
		this.at(100L, "both inside", () -> this.look(name, 0.1, 1));
		this.at(1_000L, "wait for it", () -> Harness.holdUntilStable(name, ARRIVAL_TIMEOUT_MILLIS));
		this.measure(1_000L, "inside-" + name, MEASURED_MILLIS);
		this.capture(100L, "d-" + name + "-inside");
		// Nothing comes out of a spawner for whoever is only looking.
		this.at(100L, "both beside one, as if they were playing", () -> this.toTheSpawners(name));
		this.at(ENEMIES_MILLIS, "who has come", () -> this.sayWhatItHas(name));
		this.measure(1_000L, "enemies-" + name, MEASURED_MILLIS);
		this.capture(100L, "d-" + name + "-enemies");
		this.at(100L, "both only look again", () -> Harness.command("gamemode spectator @a"));
	}

	/** The nearest one to the middle of the world. */
	private @Nullable Found find(final String name) {
		return this.search.join().stream().filter(found -> found.name().contains(name)).min((a, b) -> Double.compare(a.distanceTo(0, 0), b.distanceTo(0, 0))).orElse(null);
	}

	/** Whether both have its middle. The other end of the biggest is farther than they can see. */
	private boolean isThere(final String name) {
		Found found = this.find(name);
		if (found == null) {
			return true;
		}

		ChunkPos middle = ChunkPos.containing(found.box().getCenter());
		return Couch.contexts().stream().allMatch(player -> player.player().level().getChunkSource().hasChunk(middle.x(), middle.z()));
	}

	/** Each beside one of those nearest to the middle. Nothing can kill them. */
	private void toTheSpawners(final String name) {
		Found found = this.find(name);
		if (found == null) {
			return;
		}

		Harness.command("effect give @a minecraft:resistance infinite 4 true");
		Harness.command("effect give @a minecraft:regeneration infinite 10 true");
		Harness.command("gamemode survival @a");
		ServerLevel level = Minecraft.getInstance().getSingleplayerServer().overworld();
		BlockPos middle = found.box().getCenter();
		level.getServer().execute(() -> {
			List<BlockPos> spawners = found.box().intersectingChunks()
				.flatMap(chunk -> level.getChunk(chunk.x(), chunk.z()).getBlockEntities().values().stream())
				.filter(SpawnerBlockEntity.class::isInstance)
				.map(BlockEntity::getBlockPos)
				.sorted(Comparator.comparingDouble(middle::distSqr))
				.toList();
			for (int slot = 0; slot < Math.min(2, spawners.size()); slot++) {
				BlockPos place = spawners.get(slot);
				Harness.command("execute in minecraft:overworld run tp " + Players.name(slot) + " " + place.getX() + " " + (place.getY() + 1) + " " + place.getZ());
			}
		});
	}

	/** In {@code INSIDE} lines: what has something to keep, which for a chest with loot has to be one of Lootr's, and how many creatures. */
	private void sayWhatItHas(final String name) {
		Found found = this.find(name);
		if (found == null) {
			return;
		}

		ServerLevel level = Minecraft.getInstance().getSingleplayerServer().overworld();
		level.getServer().execute(() -> {
			Map<String, Long> blocks = found.box().intersectingChunks()
				.flatMap(chunk -> level.getChunk(chunk.x(), chunk.z()).getBlockEntities().values().stream())
				.filter(block -> found.box().isInside(block.getBlockPos()))
				.collect(Collectors.groupingBy(block -> BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(block.getType()).toString(), TreeMap::new, Collectors.counting()));
			int creatures = level.getEntitiesOfClass(Mob.class, AABB.of(found.box())).size();
			LOGGER.info("[Couchcraft/dev] INSIDE {} {} creatures, {}", name, creatures, blocks);
		});
	}

	/**
	 * Each from one side.
	 *
	 * @param away how far from the middle, as a part of its size
	 * @param towards 1 to look away from the middle, and -1 to look at it
	 */
	private void look(final String name, final double away, final int towards) {
		Found found = this.find(name);
		if (found == null) {
			LOGGER.warn("[Couchcraft/dev] There is no {} to go to", name);
			return;
		}

		BoundingBox box = found.box();
		BlockPos middle = box.getCenter();
		int distance = (int)Math.round(Math.max(box.getXSpan(), box.getZSpan()) * away) + 2;
		for (int slot = 0; slot < 2; slot++) {
			int side = slot == 0 ? -1 : 1;
			Harness.command(String.format(
				Locale.ROOT, "execute in minecraft:overworld run tp %s %d %d %d facing %d %d %d", Players.name(slot),
				middle.getX() + side * distance, middle.getY() + 2, middle.getZ() + side * distance / 2,
				middle.getX() + side * distance * (1 + towards), middle.getY(), middle.getZ() + side * distance / 2 * (1 + towards)
			));
		}
	}
}
