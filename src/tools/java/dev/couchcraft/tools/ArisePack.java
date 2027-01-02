package dev.couchcraft.tools;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;

/**
 * Turns the community's data pack of When Dungeons Arise for 26.3 into a mod for this version, with what was wrong in it put right. Used
 * by the {@code arisePack} task.
 * <p>
 * The buildings are "All Rights Reserved": what comes out is only for the computer it is made on, and neither it nor the pack may ever be
 * in this repository or in a release.
 */
public final class ArisePack {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final String PACK = "data/dungeons_arise/";
	/** In the pieces there is the old name of some loot, whose chests would be empty, and of some pools, whose decoration would be missing. */
	private static final Map<String, String> RENAMED = Map.of(
		"dungeons_arise:chests/desert_city_big", "dungeons_arise:chests/bandit_towers/bandit_towers_treasure",
		"dungeons_arise:chests/desert_city_medium", "dungeons_arise:chests/bandit_towers/bandit_towers_normal",
		"dungeons_arise:chests/desert_city_small", "dungeons_arise:chests/bandit_towers/bandit_towers_supply",
		"dungeons_arise:chests/illager_fortress_small", "dungeons_arise:chests/illager_fort/illager_fort_normal",
		"dungeons_arise:chests/mushroom_house/mushroom_house_barrel", "dungeons_arise:chests/mushroom_house/mushroom_house_barrels",
		"dungeons_arise:chests/mushroom_village/mushroom_village_weaponry", "dungeons_arise:chests/mushroom_house/mushroom_house_normal",
		"dungeons_arise:underworld/foundry/foundry_corridor_gears", "dungeons_arise:underworld/foundry/foundry_corridor_deco",
		"dungeons_arise:mechanical_nest/mechanical_nest_decoration", "dungeons_arise:mechanical_nest/mechanical_nest_decorations"
	);
	/** The same as the mod made by hand before this one, so that the two are never loaded together. */
	private static final String MOD_ID = "wda_datapack";

	private ArisePack() {
	}

	/** @param args the data pack, and the mod to write */
	public static void main(final String[] args) throws IOException {
		Path mod = Path.of(args[1]);
		convert(Path.of(args[0]), mod);
		System.out.println("Made " + mod + ". It is only for this computer");
	}

	static void convert(final Path pack, final Path mod) throws IOException {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Map<String, byte[]> files = read(pack);
		files.put("pack.mcmeta", json(packInfo()));
		files.put("fabric.mod.json", json(modInfo()));
		// The one they hang from isn't in the pack, so the game threw them away.
		for (String orphan : List.of("find_fishing_hut", "find_thornborn_towers")) {
			change(files, PACK + "advancement/" + orphan + ".json", advancement -> advancement.addProperty("parent", "dungeons_arise:wda_root"));
		}

		// It was outside, where nobody reads it. It keeps the small ones away from the big ones.
		change(files, PACK + "worldgen/structure_set/minor_structures.json", set ->
			set.getAsJsonObject("placement").add("exclusion_zone", set.remove("exclusion_zone")));
		keepTheMapsOfTheGame(files);
		write(mod, files.entrySet().parallelStream().collect(Collectors.toMap(Map.Entry::getKey, ArisePack::upToDate, (a, b) -> a, TreeMap::new)));
	}

	/** Three of its maps had the name of one of the game's, which cartographers no longer sold. With a name of their own, they sell both. */
	private static void keepTheMapsOfTheGame(final Map<String, byte[]> files) throws IOException {
		Map<String, String> own = new TreeMap<>();
		for (String map : List.of("explorer_jungle_map", "explorer_swamp_map", "village_plains_map")) {
			String name = "cartographer/2/emerald_and_compass_" + map;
			byte[] trade = files.remove("data/minecraft/villager_trade/" + name + ".json");
			if (trade != null) {
				files.put(PACK + "villager_trade/" + name + ".json", trade);
				own.put("minecraft:" + name, "dungeons_arise:" + name);
			}
		}

		change(files, "data/minecraft/tags/villager_trade/cartographer/level_2.json", tag -> {
			JsonArray trades = new JsonArray();
			for (JsonElement trade : tag.getAsJsonArray("values")) {
				trades.add(own.getOrDefault(trade.getAsString(), trade.getAsString()));
			}

			tag.add("values", trades);
		});
	}

	private static Map<String, byte[]> read(final Path pack) throws IOException {
		Map<String, byte[]> files = new TreeMap<>();
		try (ZipFile zip = new ZipFile(pack.toFile())) {
			for (ZipEntry entry : zip.stream().filter(entry -> !entry.isDirectory()).toList()) {
				files.put(entry.getName(), zip.getInputStream(entry).readAllBytes());
			}
		}

		return files;
	}

	/** The new one is complete before it gets its name. */
	private static void write(final Path mod, final Map<String, byte[]> files) throws IOException {
		Files.createDirectories(mod.toAbsolutePath().getParent());
		Path partial = mod.resolveSibling(mod.getFileName() + ".part");
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(partial))) {
			for (Map.Entry<String, byte[]> file : files.entrySet()) {
				zip.putNextEntry(new ZipEntry(file.getKey()));
				zip.write(file.getValue());
			}
		}

		Files.move(partial, mod, StandardCopyOption.REPLACE_EXISTING);
	}

	private static JsonObject packInfo() {
		int format = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).major();
		JsonObject pack = new JsonObject();
		pack.addProperty("description", "When Dungeons Arise, from the 26.3 data pack");
		pack.addProperty("min_format", format);
		pack.addProperty("max_format", format);
		JsonObject root = new JsonObject();
		root.add("pack", pack);
		return root;
	}

	private static JsonObject modInfo() {
		JsonObject mod = new JsonObject();
		mod.addProperty("schemaVersion", 1);
		mod.addProperty("id", MOD_ID);
		mod.addProperty("version", "26.4.1+home.2");
		mod.addProperty("name", "When Dungeons Arise (data pack)");
		mod.addProperty("description", "The community data pack for 26.3, for this computer only. Not to be shared: the buildings belong to their authors.");
		mod.addProperty("license", "All Rights Reserved");
		JsonObject depends = new JsonObject();
		depends.addProperty("fabric-resource-loader-v0", "*");
		mod.add("depends", depends);
		return mod;
	}

	private static byte[] json(final JsonObject json) {
		return GSON.toJson(json).getBytes(StandardCharsets.UTF_8);
	}

	private static void change(final Map<String, byte[]> files, final String name, final Consumer<JsonObject> change) throws IOException {
		byte[] before = files.get(name);
		if (before == null) {
			throw new IOException("There is no " + name + ": is it another version of the pack?");
		}

		JsonObject json = JsonParser.parseString(new String(before, StandardCharsets.UTF_8)).getAsJsonObject();
		change.accept(json);
		files.put(name, json(json));
	}

	private static byte[] upToDate(final Map.Entry<String, byte[]> file) {
		if (!file.getKey().endsWith(".nbt")) {
			return file.getValue();
		}

		try {
			CompoundTag piece = NbtIo.readCompressed(new ByteArrayInputStream(file.getValue()), NbtAccounter.unlimitedHeap());
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			NbtIo.writeCompressed(upToDate(piece), out);
			return out.toByteArray();
		} catch (IOException e) {
			throw new IllegalStateException("Could not read " + file.getKey(), e);
		}
	}

	/** Most were saved by 1.19.2, and the game would bring each one up to date every time it loads it, while someone explores. */
	static CompoundTag upToDate(final CompoundTag piece) {
		CompoundTag updated = DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), piece, NbtUtils.getDataVersion(piece, 500));
		putRight(updated);
		return NbtUtils.addCurrentDataVersion(updated);
	}

	private static void putRight(final Tag tag) {
		if (tag instanceof CompoundTag compound) {
			for (String key : List.copyOf(compound.keySet())) {
				Tag value = compound.get(key);
				if (value instanceof StringTag text && RENAMED.containsKey(text.value())) {
					compound.putString(key, RENAMED.get(text.value()));
				} else if (key.equals("attributes") && value instanceof ListTag attributes) {
					// They were saved with Forge, and the game complains about each one.
					attributes.removeIf(attribute -> attribute instanceof CompoundTag one && one.getStringOr("id", "").startsWith("forge:"));
				} else {
					putRight(value);
				}
			}
		} else if (tag instanceof ListTag list) {
			list.forEach(ArisePack::putRight);
		}
	}
}
