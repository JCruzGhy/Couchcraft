package dev.couchcraft.profile;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import dev.couchcraft.config.ConfigFiles;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.StringUtil;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** The profiles file. A world saves each guest under their profile's ID, so losing one here loses the way back to that save. */
final class ProfileStore {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int OLD_GUESTS = 3;

	private ProfileStore() {
	}

	/** A missing file means a fresh installation. Only recover when an existing file cannot be read. */
	static @Nullable List<Profile> load(final Path path) {
		List<Profile> profiles = read(path);
		if (profiles == null && Files.exists(path)) {
			for (String generation : List.of("backup", "previous")) {
				Path backup = backupPath(path, generation);
				profiles = read(backup);
				if (profiles != null) {
					LOGGER.warn("[Couchcraft] Recovered profiles from {}", backup);
					break;
				}
			}
		}

		return profiles;
	}

	private static Path backupPath(final Path path, final String generation) {
		return path.resolveSibling(path.getFileName().toString().replace(".json", "." + generation + ".json"));
	}

	/** Keep the last two sets of identities. Controller changes refresh the latest copy without rotating the older one. */
	static boolean save(final Path path, final @Nullable List<Profile> previous, final List<Profile> next) {
		if (!write(path, next)) {
			return false;
		}

		if (previous != null) {
			write(backupPath(path, "previous"), previous);
		}

		write(backupPath(path, "backup"), next);
		return true;
	}

	/**
	 * The profiles in {@code path}, or null if there is no file or it can't be read. An entry that isn't valid is skipped
	 * without affecting the others. The file itself is never changed here, and it is copied if anything in it was lost.
	 */
	static @Nullable List<Profile> read(final Path path) {
		if (Files.notExists(path)) {
			return null;
		}

		List<Profile> profiles = new ArrayList<>();
		JsonObject root;
		boolean complete = true;
		try (Reader reader = Files.newBufferedReader(path)) {
			root = JsonParser.parseReader(reader).getAsJsonObject();
			for (JsonElement element : root.getAsJsonArray("profiles")) {
				complete &= addIfValid(profiles, element);
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("[Couchcraft] Could not read {}", path, e);
			ConfigFiles.backUp(path);
			return null;
		}

		if (!complete) {
			ConfigFiles.backUp(path);
			if (profiles.isEmpty()) {
				return null;
			}
		}

		if (root.has("account")) {
			addAccount(profiles, root.get("account"));
		}

		return profiles;
	}

	/** It is apart because a profile can have its name, and because an earlier version would take it for one more profile. */
	private static void addAccount(final List<Profile> profiles, final JsonElement element) {
		try {
			JsonObject json = element.getAsJsonObject();
			profiles.add(withSettings(Profile.ofAccount(identity(json)), json));
		} catch (RuntimeException e) {
			LOGGER.warn("[Couchcraft] Could not read what was saved for the Minecraft account: {}", element, e);
		}
	}

	private static boolean addIfValid(final List<Profile> profiles, final JsonElement element) {
		try {
			JsonObject json = element.getAsJsonObject();
			NameAndId identity = identity(json);
			Profile profile = withSettings(new Profile(identity.id(), identity.name()), json);
			if (StringUtil.isValidPlayerName(profile.name) && !profile.name.isBlank() && isNew(profiles, profile)) {
				profiles.add(profile);
				return true;
			}
		} catch (RuntimeException e) {
			LOGGER.debug("[Couchcraft] Invalid profile", e);
		}

		LOGGER.warn("[Couchcraft] Skipped a profile that is invalid or repeated: {}", element);
		return false;
	}

	/** Two profiles can't share an ID (they would be one save) nor a name (the server only lets one of them in). */
	private static boolean isNew(final List<Profile> profiles, final Profile profile) {
		return profiles.stream().noneMatch(other -> other.id.equals(profile.id) || other.name.equalsIgnoreCase(profile.name));
	}

	/** The guests of version 0.1.0, which had no profiles, with the names and IDs their saves already use. */
	static List<Profile> oldGuests(final CouchConfig config, final String hostName) {
		List<Profile> profiles = new ArrayList<>();
		for (int slot = 1; slot <= OLD_GUESTS; slot++) {
			String name = config.guestName(slot, hostName);
			Profile profile = new Profile(UUIDUtil.createOfflinePlayerUUID(name), name);
			// Lists show the most recently played first: keep the old order.
			profile.lastPlayed = OLD_GUESTS - slot;
			if (isNew(profiles, profile)) {
				profiles.add(profile);
			}
		}

		return profiles;
	}

	static boolean write(final Path path, final List<Profile> profiles) {
		JsonArray array = new JsonArray();
		JsonObject root = new JsonObject();
		root.add("profiles", array);
		for (Profile profile : profiles) {
			if (profile.isAccount()) {
				root.add("account", toJson(profile));
			} else {
				array.add(toJson(profile));
			}
		}

		return ConfigFiles.write(path, root);
	}

	private static NameAndId identity(final JsonObject json) {
		return new NameAndId(UUID.fromString(json.get("id").getAsString()), json.get("name").getAsString());
	}

	private static Profile withSettings(final Profile profile, final JsonObject json) {
		profile.lastDevice = json.has("lastDevice") ? json.get("lastDevice").getAsString() : null;
		profile.lastPlayed = json.has("lastPlayed") ? json.get("lastPlayed").getAsLong() : 0L;
		profile.controls = json.has("controls") ? controlsFromJson(json.get("controls")) : null;
		profile.skin = json.has("skin") ? json.get("skin").getAsString() : null;
		profile.color = json.has("color") ? ConfigFiles.GSON.fromJson(json.get("color"), PlayerColor.class) : null;
		profile.knowsController = json.has("knowsController") && json.get("knowsController").getAsBoolean();
		return profile;
	}

	/** Settings that can't be read must not take the profile with them, because it is the way back to its saves. */
	private static @Nullable ControlSettings controlsFromJson(final JsonElement json) {
		try {
			ControlSettings controls = ConfigFiles.GSON.fromJson(json, ControlSettings.class);
			if (controls != null) {
				controls.normalize();
			}

			return controls;
		} catch (RuntimeException e) {
			LOGGER.warn("[Couchcraft] Could not read the controls of a profile, using the account's: {}", json, e);
			return null;
		}
	}

	private static JsonObject toJson(final Profile profile) {
		JsonObject json = new JsonObject();
		json.addProperty("id", profile.id.toString());
		json.addProperty("name", profile.name);
		json.addProperty("knowsController", profile.knowsController);
		json.add("color", ConfigFiles.GSON.toJsonTree(profile.color));
		if (profile.skin != null) {
			json.addProperty("skin", profile.skin);
		}

		if (profile.lastDevice != null) {
			json.addProperty("lastDevice", profile.lastDevice);
		}

		json.addProperty("lastPlayed", profile.lastPlayed);
		if (profile.controls != null) {
			json.add("controls", ConfigFiles.GSON.toJsonTree(profile.controls));
		}

		return json;
	}
}
