package dev.couchcraft.input;

import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

/** The keys that other mods add. No button of a controller is left for them, so they are chosen in {@code ModKeysScreen}. */
public final class ModKeys {
	/** Those that people look for among a hundred, in this order, and what they do in plain words. */
	private static final List<Usual> USUAL = List.of(
		new Usual("gui.xaero_open_map", "couchcraft.mods.map"),
		new Usual("gui.xaero_enlarge_map", "couchcraft.mods.minimap_size"),
		new Usual("gui.xaero_zoom_in", "couchcraft.mods.minimap_closer"),
		new Usual("gui.xaero_zoom_out", "couchcraft.mods.minimap_further"),
		new Usual("gui.xaero_new_waypoint", "couchcraft.mods.new_waypoint"),
		new Usual("gui.xaero_waypoints_key", "couchcraft.mods.waypoints"),
		new Usual("key.travelersbackpack.inventory", "couchcraft.mods.backpack"),
		new Usual("key.pingwheel.ping_location", "couchcraft.mods.point"),
		new Usual("key.trailmark.open_book", "couchcraft.mods.quests"),
		new Usual("key.trailmark.claim", "couchcraft.mods.rewards"),
		new Usual("key.toms_storage.open_terminal", "couchcraft.mods.storage"),
		new Usual("key.weaponsexpanded.toggle_bastard_sword_mode", "couchcraft.mods.weapon"),
		new Usual("key.reviveteammates.pressure", "couchcraft.mods.wound"),
		new Usual("key.magicdrive.cruise_control", "couchcraft.mods.cruise"),
		new Usual("key.magicdrive.anchor", "couchcraft.mods.anchor")
	);
	private static Set<KeyMapping> minecrafts = Set.of();

	private ModKeys() {
	}

	/** @param key its name for the game */
	private record Usual(String key, String text) {
	}

	/** One thing that can be done with a mod. */
	public record Action(Component name, KeyMapping key) {
	}

	/** Those that go together: of the same mod, or the usual ones of all of them. */
	public record Section(Component name, List<Action> actions) {
	}

	/** @param keys all there are before the other mods add theirs */
	public static void setMinecrafts(final KeyMapping[] keys) {
		minecrafts = Set.of(keys);
	}

	static boolean exist(final KeyMapping[] keys) {
		return Arrays.stream(keys).anyMatch(ModKeys::isForTheMenu);
	}

	/** In the order of Minecraft's own settings, which keeps those of each category together. */
	public static List<KeyMapping> of(final KeyMapping[] keys) {
		return Arrays.stream(keys).filter(ModKeys::isForTheMenu).sorted().toList();
	}

	/** The usual ones first, if there are any, and then all of each mod with the names it gives them. */
	public static List<Section> sections(final KeyMapping[] keys) {
		List<KeyMapping> all = of(keys);
		List<Section> sections = new ArrayList<>();
		List<Action> usual = USUAL.stream()
			.flatMap(each -> all.stream().filter(key -> key.getName().equals(each.key)).map(key -> new Action(Component.translatable(each.text), key)))
			.toList();
		if (!usual.isEmpty()) {
			sections.add(new Section(Component.translatable("couchcraft.mods.usual"), usual));
		}

		Map<KeyMapping.Category, List<Action>> byCategory = new LinkedHashMap<>();
		all.forEach(key -> byCategory.computeIfAbsent(key.getCategory(), category -> new ArrayList<>()).add(new Action(Component.translatable(key.getName()), key)));
		byCategory.forEach((category, actions) -> sections.add(new Section(category.label(), actions)));
		return sections;
	}

	/** What it does: in plain words for the usual ones, and what the mod says for the others. */
	static Component nameOf(final KeyMapping key) {
		return USUAL.stream().filter(usual -> usual.key.equals(key.getName())).findFirst().map(usual -> Component.translatable(usual.text)).orElse(Component.translatable(key.getName()));
	}

	static boolean isForTheMenu(final KeyMapping key) {
		return !minecrafts.contains(key) && worksInTheWorld(key);
	}

	/** With Fabric API a key can be only for menus. Then it never says it is down in the world, even if it is. */
	private static boolean worksInTheWorld(final KeyMapping key) {
		KeyMappingAccessor access = (KeyMappingAccessor)key;
		boolean down = access.couchcraft$isDownRaw();
		access.couchcraft$setDownRaw(true);
		boolean works = key.isDown();
		access.couchcraft$setDownRaw(down);
		return works;
	}
}
