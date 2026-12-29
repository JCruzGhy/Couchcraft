package dev.couchcraft.input;

import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.KeyMapping;

/** The keys that other mods add. No button of a controller is left for them, so they go on the {@link KeyWheel}. */
public final class ModKeys {
	private static Set<KeyMapping> minecrafts = Set.of();

	private ModKeys() {
	}

	/** @param keys all there are before the other mods add theirs */
	public static void setMinecrafts(final KeyMapping[] keys) {
		minecrafts = Set.of(keys);
	}

	static boolean exist(final KeyMapping[] keys) {
		return Arrays.stream(keys).anyMatch(ModKeys::isForTheWheel);
	}

	/** In the order of Minecraft's own settings, which keeps those of each category together. */
	public static List<KeyMapping> of(final KeyMapping[] keys) {
		return Arrays.stream(keys).filter(ModKeys::isForTheWheel).sorted().toList();
	}

	private static boolean isForTheWheel(final KeyMapping key) {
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
