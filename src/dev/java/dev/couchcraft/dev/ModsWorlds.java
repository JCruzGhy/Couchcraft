package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.jspecify.annotations.Nullable;

/** P2 goes to what the mods add to the world, while P1 stays: every dimension, and a biome and a structure of each mod in Minecraft's own. */
final class ModsWorlds extends Steps {
	private static final long TRAVEL_TIMEOUT_MILLIS = 60_000L;
	private static final int FAR_IN_BLOCKS = 6_400;
	private static final int FAR_IN_CHUNKS = 100;
	/** Above most trees and hills. */
	private static final int FLIGHT_HEIGHT = 130;
	/** In the middle of the caves. Its roof is at 128. */
	private static final int NETHER_HEIGHT = 70;

	@Override
	void write() {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		this.at(100L, "P1 to the arena", () -> Arena.toViewpoint(0));
		this.at(100L, "P2 can fly", () -> Harness.command("gamemode spectator " + Players.name(1)));
		server.levelKeys().stream().filter(ModsWorlds::isFromAMod).sorted().forEach(this::visitDimension);

		for (ResourceKey<Level> dimension : List.of(Level.OVERWORLD, Level.NETHER, Level.END)) {
			ServerLevel world = server.getLevel(dimension);
			String where = dimension == Level.OVERWORLD ? "-" : "-" + dimension.identifier().getPath() + "-";
			Stream<Holder<?>> biomes = world.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream().map(Function.identity());
			modsIn(biomes).forEach(mod -> this.visitPlace("biome" + where + mod, dimension, level -> biomeOf(level, mod)));
			Stream<Holder<?>> structures = structuresIn(world).map(Function.identity());
			modsIn(structures).forEach(mod -> this.visitPlace("structure" + where + mod, dimension, level -> structureOf(level, mod)));
		}

		this.at(100L, "P2 comes back", () -> {
			Harness.command("gamemode creative " + Players.name(1));
			ModsSuite.toTheirPlaces(1.0);
		});
		this.at(500L, "wait for P2", () -> Harness.holdUntilStable("P2 back", TRAVEL_TIMEOUT_MILLIS));
	}

	private static boolean isFromAMod(final ResourceKey<?> key) {
		return ModsSuite.isFromAMod(key.identifier());
	}

	private static List<String> modsIn(final Stream<Holder<?>> things) {
		return things.map(ModsWorlds::idOf).filter(ModsSuite::isFromAMod).map(Identifier::getNamespace).distinct().sorted().toList();
	}

	private static Identifier idOf(final Holder<?> thing) {
		return thing.unwrapKey().orElseThrow().identifier();
	}

	private static boolean isFrom(final Holder<?> thing, final String mod) {
		return idOf(thing).getNamespace().equals(mod);
	}

	private static @Nullable BlockPos biomeOf(final ServerLevel level, final String mod) {
		Pair<BlockPos, ?> found = level.findClosestBiome3d(biome -> isFrom(biome, mod), Arena.at(0, 0, 0), FAR_IN_BLOCKS, 64, 64);
		return found == null ? null : found.getFirst();
	}

	/** Not those of other dimensions, which it would look for without end. */
	private static Stream<Holder<Structure>> structuresIn(final ServerLevel level) {
		return level.getChunkSource().getGeneratorState().possibleStructureSets().stream()
			.flatMap(set -> set.value().structures().stream())
			.map(StructureSet.StructureSelectionEntry::structure);
	}

	private static @Nullable BlockPos structureOf(final ServerLevel level, final String mod) {
		HolderSet<Structure> wanted = HolderSet.direct(structuresIn(level).filter(structure -> isFrom(structure, mod)).toList());
		Pair<BlockPos, ?> found = level.getChunkSource().getGenerator().findNearestMapStructure(level, wanted, Arena.at(0, 0, 0), FAR_IN_CHUNKS, false);
		return found == null ? null : found.getFirst();
	}

	private void visitDimension(final ResourceKey<Level> dimension) {
		String name = "dimension-" + dimension.identifier().getPath();
		this.at(100L, "P2 to " + name, () -> fly(dimension, BlockPos.ZERO));
		this.look(name);
		this.at(100L, "check who is there", () -> {
			Players.checkDimension(0, Level.OVERWORLD);
			Players.checkDimension(1, dimension);
		});
	}

	/** @param search on the thread of the server */
	private void visitPlace(final String name, final ResourceKey<Level> dimension, final Function<ServerLevel, @Nullable BlockPos> search) {
		AtomicReference<@Nullable BlockPos> place = new AtomicReference<>();
		this.at(100L, "look for " + name, () -> {
			IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
			server.execute(() -> place.set(search.apply(server.getLevel(dimension))));
			Harness.holdUntil(name, TRAVEL_TIMEOUT_MILLIS, () -> place.get() != null);
		});
		this.at(100L, "P2 goes there", () -> fly(dimension, place.get()));
		this.look(name);
		this.at(100L, "check only P2 went", () -> {
			double p1 = Players.get(0).player().position().horizontalDistance();
			double p2 = Players.get(1).player().position().horizontalDistance();
			check(name, Math.abs(p1 - p2) > 1.0 && Players.areIn(2), "P1 is " + p1 + " blocks from the middle of the world, and P2 " + p2);
		});
	}

	private static void fly(final ResourceKey<Level> dimension, final BlockPos place) {
		Harness.command(String.format("execute in %s run tp %s %d %d %d 0 40", dimension.identifier(), Players.name(1), place.getX(), dimension == Level.NETHER ? NETHER_HEIGHT : FLIGHT_HEIGHT, place.getZ() - 40));
	}

	private void look(final String name) {
		this.at(500L, "wait for " + name, () -> Harness.holdUntilStable(name, TRAVEL_TIMEOUT_MILLIS));
		this.capture(1_500L, name);
	}
}
