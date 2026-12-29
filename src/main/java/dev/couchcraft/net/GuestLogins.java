package dev.couchcraft.net;

import com.mojang.authlib.GameProfile;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * Who the guests that are, or may still be, logged in are. Written on the render thread, read on the server's.
 * Someone on the network can have a guest's name, but not their ID.
 */
public final class GuestLogins {
	private static final Map<String, GameProfile> BY_NAME = new ConcurrentHashMap<>();

	private GuestLogins() {
	}

	private static String key(final String name) {
		return name.toLowerCase(Locale.ROOT);
	}

	public static void add(final GameProfile guest) {
		BY_NAME.put(key(guest.name()), guest);
	}

	public static void remove(final String name) {
		BY_NAME.remove(key(name));
	}

	/** The guest logging in as {@code name}, with the fixed ID they save under. */
	public static @Nullable GameProfile of(final String name) {
		return BY_NAME.get(key(name));
	}

	public static boolean contains(final UUID id) {
		return BY_NAME.values().stream().anyMatch(guest -> guest.id().equals(id));
	}
}
