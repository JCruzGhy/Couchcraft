package dev.couchcraft.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.TagParser;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** With a pack made up here: nothing of the real one can be in the repository. */
class ArisePackTest {
	private static final String ADVANCEMENT = "{\"parent\": \"dungeons_arise:find_small_prairie_house\"}";
	private static final Map<String, String> PACK = Map.of(
		"data/dungeons_arise/advancement/find_fishing_hut.json", ADVANCEMENT,
		"data/dungeons_arise/advancement/find_thornborn_towers.json", ADVANCEMENT,
		"data/dungeons_arise/worldgen/structure_set/minor_structures.json", "{\"placement\": {\"spacing\": 45}, \"exclusion_zone\": {\"chunk_count\": 10}}",
		"data/minecraft/villager_trade/cartographer/2/emerald_and_compass_explorer_jungle_map.json", "{\"xp\": 5}",
		"data/minecraft/tags/villager_trade/cartographer/level_2.json",
		"{\"values\": [\"minecraft:cartographer/2/glass_pane_emerald\", \"minecraft:cartographer/2/emerald_and_compass_explorer_jungle_map\"]}",
		"data/dungeons_arise/other.json", "{ }"
	);

	@BeforeAll
	static void start() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	private static CompoundTag piece(final String entity) throws Exception {
		CompoundTag piece = TagParser.parseCompoundFully("{entities: [{nbt: " + entity + "}], palette: [], blocks: [], size: [1, 1, 1]}");
		return ArisePack.upToDate(NbtUtils.addCurrentDataVersion(piece));
	}

	private static CompoundTag entityIn(final CompoundTag piece) {
		return piece.getListOrEmpty("entities").getCompoundOrEmpty(0).getCompoundOrEmpty("nbt");
	}

	@Test
	void whatForgeSavedGoesAndTheHealthStays() throws Exception {
		CompoundTag entity = entityIn(piece("{id: 'minecraft:husk', attributes: [{id: 'forge:swim_speed', base: 1.0d}, {id: 'minecraft:max_health', base: 60.0d}]}"));

		assertEquals(1, entity.getListOrEmpty("attributes").size());
		assertEquals(60.0, entity.getListOrEmpty("attributes").getCompoundOrEmpty(0).getDoubleOr("base", 0.0));
	}

	@Test
	void whoeverRidesAnotherIsPutRightToo() throws Exception {
		CompoundTag entity = entityIn(piece("{id: 'minecraft:horse', Passengers: [{id: 'minecraft:husk', attributes: [{id: 'forge:entity_gravity'}]}]}"));

		assertTrue(entity.getListOrEmpty("Passengers").getCompoundOrEmpty(0).getListOrEmpty("attributes").isEmpty());
	}

	@Test
	void chestsHaveTheLootThatExists() throws Exception {
		CompoundTag entity = entityIn(piece("{id: 'minecraft:chest_minecart', LootTable: 'dungeons_arise:chests/desert_city_big'}"));

		assertEquals("dungeons_arise:chests/bandit_towers/bandit_towers_treasure", entity.getStringOr("LootTable", ""));
	}

	@Test
	void thePackBecomesAMod(@TempDir final Path directory) throws IOException {
		Path mod = directory.resolve("mod.jar");
		ArisePack.convert(zip(directory.resolve("pack.zip"), PACK), mod);

		try (ZipFile made = new ZipFile(mod.toFile())) {
			assertEquals("wda_datapack", json(made, "fabric.mod.json").get("id").getAsString());
			assertEquals("dungeons_arise:wda_root", json(made, "data/dungeons_arise/advancement/find_fishing_hut.json").get("parent").getAsString());
			JsonObject set = json(made, "data/dungeons_arise/worldgen/structure_set/minor_structures.json");
			assertEquals(10, set.getAsJsonObject("placement").getAsJsonObject("exclusion_zone").get("chunk_count").getAsInt());
			assertEquals("{ }", new String(made.getInputStream(made.getEntry("data/dungeons_arise/other.json")).readAllBytes(), StandardCharsets.UTF_8));
		}
	}

	@Test
	void cartographersStillSellTheMapsOfTheGame(@TempDir final Path directory) throws IOException {
		Path mod = directory.resolve("mod.jar");
		ArisePack.convert(zip(directory.resolve("pack.zip"), PACK), mod);

		try (ZipFile made = new ZipFile(mod.toFile())) {
			assertNull(made.getEntry("data/minecraft/villager_trade/cartographer/2/emerald_and_compass_explorer_jungle_map.json"));
			assertEquals(5, json(made, "data/dungeons_arise/villager_trade/cartographer/2/emerald_and_compass_explorer_jungle_map.json").get("xp").getAsInt());
			String trades = json(made, "data/minecraft/tags/villager_trade/cartographer/level_2.json").get("values").toString();
			assertEquals("[\"minecraft:cartographer/2/glass_pane_emerald\",\"dungeons_arise:cartographer/2/emerald_and_compass_explorer_jungle_map\"]", trades);
		}
	}

	@Test
	void anotherPackIsNotTakenForThatOne(@TempDir final Path directory) throws IOException {
		Path pack = zip(directory.resolve("pack.zip"), Map.of("pack.mcmeta", "{}"));

		assertThrows(IOException.class, () -> ArisePack.convert(pack, directory.resolve("mod.jar")));
		assertTrue(Files.notExists(directory.resolve("mod.jar")));
	}

	private static Path zip(final Path path, final Map<String, String> files) throws IOException {
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(path))) {
			for (Map.Entry<String, String> file : files.entrySet()) {
				zip.putNextEntry(new ZipEntry(file.getKey()));
				zip.write(file.getValue().getBytes(StandardCharsets.UTF_8));
			}
		}

		return path;
	}

	private static JsonObject json(final ZipFile zip, final String name) throws IOException {
		return JsonParser.parseString(new String(zip.getInputStream(zip.getEntry(name)).readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
	}
}
