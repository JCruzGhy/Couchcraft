package dev.couchcraft.profile;

import com.mojang.logging.LogUtils;
import dev.couchcraft.ConfigFiles;
import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Guest profiles, stored in {@code config/couchcraft-profiles.json}. Until that file exists, they are the guests of
 * version 0.1.0 (Player2..4) with the IDs those players already had, so no existing saves are lost.
 */
public final class Profiles {
	public static final int MAX_NAME_LENGTH = 16;
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final List<Profile> PROFILES = new ArrayList<>();
	private static boolean loaded;

	private Profiles() {
	}

	/** All profiles, most recently played first. */
	public static List<Profile> all() {
		ensureLoaded();
		List<Profile> sorted = new ArrayList<>(PROFILES);
		sorted.sort(Comparator.comparingLong(Profile::lastPlayed).reversed());
		return sorted;
	}

	/** The player currently using {@code profile}, if any. */
	public static @Nullable PlayerContext playerUsing(final Profile profile) {
		if (!Couch.ready()) {
			return null;
		}

		for (PlayerContext context : Couch.contexts()) {
			if (context.profile != null && context.profile.id.equals(profile.id) && !context.isRemoved()) {
				return context;
			}
		}

		return null;
	}

	public static boolean inUse(final Profile profile) {
		return playerUsing(profile) != null;
	}

	/** The free profile this controller played with most recently, or the most recent free profile. */
	public static @Nullable Profile suggestFor(final @Nullable String deviceKey) {
		Profile fallback = null;
		for (Profile profile : all()) {
			if (inUse(profile)) {
				continue;
			}

			if (deviceKey != null && deviceKey.equals(profile.lastDevice)) {
				return profile;
			}

			if (fallback == null) {
				fallback = profile;
			}
		}

		return fallback;
	}

	public static @Nullable Profile firstFree() {
		return suggestFor(null);
	}

	/** Why {@code name} can't be used for {@code profile} (null to create), or null if it's fine. */
	public static @Nullable Component problemWith(final String name, final @Nullable Profile profile) {
		if (name.length() < 3) {
			return Component.translatable("couchcraft.name.too_short");
		}

		if (name.length() > MAX_NAME_LENGTH || !name.chars().allMatch(Profiles::isNameChar)) {
			return Component.translatable("couchcraft.name.invalid");
		}

		if (name.equalsIgnoreCase(Minecraft.getInstance().getUser().getName())) {
			return Component.translatable("couchcraft.name.host");
		}

		for (Profile other : all()) {
			if (other != profile && other.name.equalsIgnoreCase(name)) {
				return Component.translatable("couchcraft.name.taken");
			}
		}

		return null;
	}

	public static boolean isNameChar(final int c) {
		return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_';
	}

	public static Profile create(final String name) {
		ensureLoaded();
		// A new profile starts with the ID a player of that name always had, so a world that already knows
		// "Steve" from earlier still has Steve's things; renaming later keeps this ID.
		UUID id = UUIDUtil.createOfflinePlayerUUID(name);
		for (Profile other : PROFILES) {
			if (other.id.equals(id)) {
				id = UUID.randomUUID();
				break;
			}
		}

		Profile profile = new Profile(id, name);
		profile.lastPlayed = System.currentTimeMillis();
		PROFILES.add(profile);
		save();
		LOGGER.info("[Couchcraft] Created profile {}", name);
		return profile;
	}

	public static void rename(final Profile profile, final String name) {
		LOGGER.info("[Couchcraft] Renamed profile {} to {} (saves stay with it)", profile.name, name);
		profile.name = name;
		save();
	}

	public static void delete(final Profile profile) {
		PROFILES.remove(profile);
		save();
		LOGGER.info("[Couchcraft] Deleted profile {}", profile.name);
	}

	/** Remembers that {@code profile} just started playing, with {@code deviceKey} if it's on a controller. */
	public static void markPlayed(final Profile profile, final @Nullable String deviceKey) {
		profile.lastPlayed = System.currentTimeMillis();
		if (deviceKey != null) {
			for (Profile other : PROFILES) {
				if (other != profile && deviceKey.equals(other.lastDevice)) {
					other.lastDevice = null;
				}
			}

			profile.lastDevice = deviceKey;
		}

		save();
	}

	/** A free default name like "Player5". */
	public static String suggestName() {
		for (int n = 2; ; n++) {
			String name = "Player" + n;
			if (problemWith(name, null) == null) {
				return name;
			}
		}
	}

	// ---------------------------------------------------------------- storage

	private static Path path() {
		return ConfigFiles.path("couchcraft-profiles.json");
	}

	private static void ensureLoaded() {
		if (loaded) {
			return;
		}

		loaded = true;
		List<Profile> saved = ProfileStore.read(path());
		PROFILES.addAll(saved != null ? saved : ProfileStore.oldGuests(CouchConfig.get(), Minecraft.getInstance().getUser().getName()));
	}

	private static void save() {
		ProfileStore.write(path(), PROFILES);
	}
}
