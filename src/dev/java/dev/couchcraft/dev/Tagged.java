package dev.couchcraft.dev;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;

/** In which dimensions there are creatures with some tag, as the server says. It is asked first, and it answers a little later. */
final class Tagged {
	private static final Map<String, List<ResourceKey<Level>>> PLACES = new ConcurrentHashMap<>();

	private Tagged() {
	}

	static void ask(final String... tags) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		server.execute(() -> {
			for (String tag : tags) {
				PLACES.put(tag, server.levelKeys().stream().flatMap(key -> inside(server.getLevel(key), tag).stream().map(entity -> key)).toList());
			}
		});
	}

	private static List<? extends Entity> inside(final ServerLevel level, final String tag) {
		return level.getEntities(EntityTypeTest.forClass(Entity.class), entity -> entity.entityTags().contains(tag));
	}

	/** One for each creature. */
	static List<ResourceKey<Level>> places(final String tag) {
		return PLACES.getOrDefault(tag, List.of());
	}
}
