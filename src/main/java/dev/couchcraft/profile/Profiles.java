package dev.couchcraft.profile;

import com.mojang.logging.LogUtils;
import dev.couchcraft.config.ConfigFiles;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.DeviceKey;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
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
	private static @Nullable Profiles instance;
	private final Path path;
	private final String hostName;
	private final List<Profile> profiles;

	public Profiles(final Path path, final String hostName) {
		this.path = path;
		this.hostName = hostName;
		List<Profile> saved = ProfileStore.load(path);
		this.profiles = saved != null ? saved : ProfileStore.oldGuests(CouchConfig.get(), hostName);
	}

	public static Profiles get() {
		if (instance == null) {
			instance = new Profiles(ConfigFiles.path("couchcraft-profiles.json"), Minecraft.getInstance().getUser().getName());
		}

		return instance;
	}

	/** All profiles, most recently played first. */
	public List<Profile> all() {
		List<Profile> sorted = new ArrayList<>(this.profiles);
		sorted.sort(Comparator.comparingLong(Profile::lastPlayed).reversed());
		return sorted;
	}

	/** The one that saves under that ID, if any. */
	public @Nullable Profile byId(final UUID id) {
		return this.profiles.stream().filter(profile -> profile.id.equals(id)).findFirst().orElse(null);
	}

	/** The player currently using {@code profile}, if any. */
	public static @Nullable PlayerContext playerUsing(final Profile profile) {
		return Couch.contexts().stream().filter(player -> player.profile() != null && player.profile().id.equals(profile.id)).findFirst().orElse(null);
	}

	public static boolean inUse(final Profile profile) {
		return playerUsing(profile) != null;
	}

	/** The free profile this controller last played with, or else the most recent free profile. */
	public @Nullable Profile suggestFor(final @Nullable String deviceKey) {
		List<Profile> free = this.all().stream().filter(profile -> !inUse(profile)).toList();
		return free.stream()
			.filter(profile -> deviceKey != null && deviceKey.equals(profile.lastDevice))
			.findFirst()
			.or(() -> free.stream().filter(profile -> DeviceKey.canBeSame(profile.lastDevice, deviceKey)).findFirst())
			.or(() -> free.stream().findFirst())
			.orElse(null);
	}

	/** A picker or editor can outlive a deletion, even if a new profile now has the same UUID. */
	public @Nullable Component unavailable(final Profile profile) {
		if (!this.profiles.contains(profile)) {
			return Component.translatable("couchcraft.profiles.removed");
		}

		return inUse(profile) ? Component.translatable("couchcraft.join.in_use", profile.name()) : null;
	}

	/** Why {@code name} can't be used for {@code profile} (null to create), or null if it's fine. */
	public @Nullable Component problemWith(final String name, final @Nullable Profile profile) {
		if (profile != null) {
			Component issue = this.unavailable(profile);
			if (issue != null) {
				return issue;
			}
		}

		if (name.length() < 3) {
			return Component.translatable("couchcraft.name.too_short");
		}

		if (name.length() > MAX_NAME_LENGTH || !name.chars().allMatch(Profiles::isNameChar)) {
			return Component.translatable("couchcraft.name.invalid");
		}

		if (name.equalsIgnoreCase(this.hostName)) {
			return Component.translatable("couchcraft.name.host");
		}

		for (Profile other : this.all()) {
			if (other != profile && other.name.equalsIgnoreCase(name)) {
				return Component.translatable("couchcraft.name.taken");
			}
		}

		return null;
	}

	public static boolean isNameChar(final int c) {
		return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_';
	}

	public @Nullable Profile create(final String name) {
		if (this.problemWith(name, null) != null) {
			return null;
		}

		// A new profile starts with the ID a player of that name always had, so a world that already knows
		// "Steve" from earlier still has Steve's things; renaming later keeps this ID.
		UUID id = UUIDUtil.createOfflinePlayerUUID(name);
		for (Profile other : this.profiles) {
			if (other.id.equals(id)) {
				id = UUID.randomUUID();
				break;
			}
		}

		Profile profile = new Profile(id, name);
		profile.lastPlayed = System.currentTimeMillis();
		List<Profile> next = new ArrayList<>(this.profiles);
		next.add(profile);
		if (!this.save(next)) {
			return null;
		}

		this.profiles.add(profile);
		LOGGER.info("[Couchcraft] Created profile {}", name);
		return profile;
	}

	public @Nullable Component rename(final Profile profile, final String name) {
		Component issue = this.problemWith(name, profile);
		if (issue != null) {
			return issue;
		}

		Profile renamed = profile.copy();
		renamed.name = name;
		if (!this.save(this.replacing(profile, renamed))) {
			return saveFailure();
		}

		LOGGER.info("[Couchcraft] Renamed profile {} to {} (saves stay with it)", profile.name, name);
		profile.name = name;
		return null;
	}

	public @Nullable Component delete(final Profile profile) {
		Component issue = this.unavailable(profile);
		if (issue != null) {
			return issue;
		}

		List<Profile> next = new ArrayList<>(this.profiles);
		next.remove(profile);
		if (!this.save(next)) {
			return saveFailure();
		}

		this.profiles.remove(profile);
		LOGGER.info("[Couchcraft] Deleted profile {}", profile.name);
		return null;
	}

	/** Also while someone plays with it, who notices straight away. One that ends up like P1's goes back to following them. */
	public @Nullable Component changeControls(final Profile profile, final ControlSettings controls) {
		ControlSettings own = controls.isSameAs(CouchConfig.get().controls) ? null : controls;
		return this.change(profile, changing -> changing.controls = own);
	}

	/** Also while someone plays with it: everyone sees it straight away. */
	public @Nullable Component changeSkin(final Profile profile, final String skin) {
		return this.change(profile, changing -> changing.skin = skin);
	}

	/** First in the file and then in the profile itself, which players and open menus hold. What went wrong, or null. */
	private @Nullable Component change(final Profile profile, final Consumer<Profile> change) {
		if (!this.profiles.contains(profile)) {
			return Component.translatable("couchcraft.profiles.removed");
		}

		Profile changed = profile.copy();
		change.accept(changed);
		if (!ProfileStore.save(this.path, null, this.replacing(profile, changed))) {
			return saveFailure();
		}

		change.accept(profile);
		return null;
	}

	/** So the picture of the controller comes up once. If it can't be saved, it will come up again another day. */
	public void markKnowsController(final Profile profile) {
		if (this.profiles.contains(profile)) {
			profile.knowsController = true;
			ProfileStore.save(this.path, null, this.profiles);
		}
	}

	private List<Profile> replacing(final Profile profile, final Profile changed) {
		List<Profile> next = new ArrayList<>(this.profiles);
		next.set(next.indexOf(profile), changed);
		return next;
	}

	/** Remembers that {@code profile} just started playing, with {@code deviceKey} if it's on a controller. */
	public boolean markPlayed(final Profile profile, final @Nullable String deviceKey) {
		int index = this.profiles.indexOf(profile);
		if (index < 0) {
			return false;
		}

		List<Profile> next = this.profiles.stream().map(Profile::copy).toList();
		next.get(index).lastPlayed = System.currentTimeMillis();
		if (deviceKey != null) {
			for (Profile other : next) {
				if (deviceKey.equals(other.lastDevice)) {
					other.lastDevice = null;
				}
			}

			next.get(index).lastDevice = deviceKey;
		}

		if (!ProfileStore.save(this.path, null, next)) {
			return false;
		}

		// Keep the objects held by active players and open pickers.
		for (int i = 0; i < next.size(); i++) {
			this.profiles.get(i).lastPlayed = next.get(i).lastPlayed;
			this.profiles.get(i).lastDevice = next.get(i).lastDevice;
		}

		return true;
	}

	/** A free default name like "Player5". */
	public String suggestName() {
		for (int n = 2; ; n++) {
			String name = "Player" + n;
			if (this.problemWith(name, null) == null) {
				return name;
			}
		}
	}

	public static Component saveFailure() {
		return Component.translatable("couchcraft.profiles.save_failed");
	}

	private boolean save(final List<Profile> next) {
		return ProfileStore.save(this.path, this.profiles, next);
	}
}
