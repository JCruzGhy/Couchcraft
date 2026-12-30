package dev.couchcraft.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import dev.couchcraft.context.ThreePlayerLayout;
import dev.couchcraft.context.TwoPlayerLayout;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * {@code config/couchcraft.json}. Every field has a sensible default, so a missing or partial file is fine.
 */
public final class CouchConfig {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String FILE_NAME = "couchcraft.json";
	private static CouchConfig instance = new CouchConfig();

	/** STACKED (P1 on top, the console default) or SIDE_BY_SIDE. */
	public TwoPlayerLayout twoPlayerLayout = TwoPlayerLayout.STACKED;
	public ThreePlayerLayout threePlayerLayout = ThreePlayerLayout.WIDE_TOP;
	/** Whether players can go straight to another one, from the pause menu. */
	public boolean canGoToPlayers = true;
	/** What guests were called before profiles existed. Only read to create the first profiles. */
	public String[] guestNames = {"Player2", "Player3", "Player4"};
	/** When the world has cheats enabled, guests may use commands too. */
	public boolean guestsInheritCheats = true;
	/** Those of the Minecraft account, and of the profiles that have none of their own. */
	public ControlSettings controls = new ControlSettings();
	/** Whether to choose who P1 is each time a world opens. Some worlds ask by themselves, see {@link SharedWorld}. */
	public boolean askWhoPlays;
	/** The ID of the profile that opens the worlds that don't ask. Null for the Minecraft account. */
	public @Nullable UUID whoPlays;
	public boolean showJoinHint = true;
	/** Couch players are often looking at a TV while the window has focus elsewhere. */
	public boolean padsInBackground = true;

	public static CouchConfig get() {
		return instance;
	}

	public static void load() {
		instance = read(ConfigFiles.path(FILE_NAME));
	}

	public static boolean save() {
		return instance.write(ConfigFiles.path(FILE_NAME));
	}

	/** What went wrong, or null if they were saved. */
	public static @Nullable Component changeControls(final ControlSettings controls) {
		JsonObject changed = ConfigFiles.GSON.toJsonTree(instance).getAsJsonObject();
		changed.add("controls", ConfigFiles.GSON.toJsonTree(controls));
		if (!ConfigFiles.write(ConfigFiles.path(FILE_NAME), changed)) {
			return saveFailure();
		}

		instance.controls = controls.copy();
		return null;
	}

	public static Component saveFailure() {
		return Component.translatable("couchcraft.settings.save_failed");
	}

	/** Reads {@code path}, creating it if it doesn't exist. A file that can't be read is left as it is. */
	static CouchConfig read(final Path path) {
		CouchConfig config = new CouchConfig();
		if (Files.notExists(path)) {
			ConfigFiles.write(path, ConfigFiles.GSON.toJsonTree(config));
			return config;
		}

		try (Reader reader = Files.newBufferedReader(path)) {
			config = fromJson(JsonParser.parseReader(reader).getAsJsonObject());
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("[Couchcraft] Could not read {}, using the default settings", path, e);
			ConfigFiles.backUp(path);
		}

		config.normalize();
		return config;
	}

	private static CouchConfig fromJson(final JsonObject json) {
		CouchConfig config = ConfigFiles.GSON.fromJson(json, CouchConfig.class);
		if (!json.has("controls")) {
			// Up to 0.3.0-beta.1 they were next to the other settings.
			config.controls = ConfigFiles.GSON.fromJson(json, ControlSettings.class);
		}

		return config;
	}

	boolean write(final Path path) {
		if (ConfigFiles.write(path, ConfigFiles.GSON.toJsonTree(this))) {
			return true;
		}

		// Widgets in another player's open settings screen still hold this instance.
		CouchConfig saved = Files.notExists(path) ? new CouchConfig() : read(path);
		this.twoPlayerLayout = saved.twoPlayerLayout;
		this.threePlayerLayout = saved.threePlayerLayout;
		this.canGoToPlayers = saved.canGoToPlayers;
		this.guestNames = saved.guestNames;
		this.guestsInheritCheats = saved.guestsInheritCheats;
		this.askWhoPlays = saved.askWhoPlays;
		this.whoPlays = saved.whoPlays;
		this.controls = saved.controls;
		this.showJoinHint = saved.showJoinHint;
		this.padsInBackground = saved.padsInBackground;
		return false;
	}

	/** Replaces what someone editing the file by hand can get wrong: nulls and unknown names. */
	private void normalize() {
		CouchConfig defaults = new CouchConfig();
		if (this.twoPlayerLayout == null) {
			this.twoPlayerLayout = defaults.twoPlayerLayout;
		}

		if (this.threePlayerLayout == null) {
			this.threePlayerLayout = defaults.threePlayerLayout;
		}

		if (this.guestNames == null) {
			this.guestNames = defaults.guestNames;
		}

		if (this.controls == null) {
			this.controls = defaults.controls;
		}

		this.controls.normalize();
	}

	/** The name version 0.1.0 gave the guest in {@code slot} (1-3), whose saves are under that name's offline ID. */
	public String guestName(final int slot, final String hostName) {
		String name = slot - 1 < this.guestNames.length ? this.guestNames[slot - 1] : null;
		if (name == null || !StringUtil.isValidPlayerName(name) || name.isBlank()) {
			name = "Player" + (slot + 1);
		}

		if (name.equalsIgnoreCase(hostName)) {
			name = "Guest" + (slot + 1);
		}

		return name;
	}
}
