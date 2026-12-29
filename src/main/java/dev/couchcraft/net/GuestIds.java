package dev.couchcraft.net;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/**
 * The save IDs of the guests that are, or may still be, logged in. Written on the render thread, read on the server's.
 * Someone on the network can have a guest's name, but not their ID.
 */
public final class GuestIds {
	private static final Map<String, UUID> BY_NAME = new ConcurrentHashMap<>();

	private GuestIds() {
	}

	private static String key(final String name) {
		return name.toLowerCase(Locale.ROOT);
	}

	public static void add(final String name, final UUID id) {
		BY_NAME.put(key(name), id);
	}

	public static void remove(final String name) {
		BY_NAME.remove(key(name));
	}

	/** The fixed save ID of the guest logging in as {@code name}. */
	public static @Nullable UUID of(final String name) {
		return BY_NAME.get(key(name));
	}

	public static boolean contains(final UUID id) {
		return BY_NAME.containsValue(id);
	}
}
