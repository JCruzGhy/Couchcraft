package dev.couchcraft.config;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.TwoPlayerLayout;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;

/**
 * {@code config/couchcraft.json}. Every field has a sensible default, so a missing or partial file is fine.
 */
public final class CouchConfig {
	/** Vertical look speed for each degree of horizontal, as in the defaults. */
	public static final float PITCH_PER_YAW = 190.0F / 280.0F;
	public static final Range LOOK_SPEED_YAW = new Range(60.0F, 600.0F);
	public static final Range LOOK_SPEED_PITCH = new Range(LOOK_SPEED_YAW.min * PITCH_PER_YAW, LOOK_SPEED_YAW.max * PITCH_PER_YAW);
	public static final Range STICK_DEADZONE = new Range(0.05F, 0.40F);
	public static final Range CURSOR_SPEED = new Range(100.0F, 800.0F);

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String FILE_NAME = "couchcraft.json";
	private static CouchConfig instance = new CouchConfig();

	/** STACKED (P1 on top, the console default) or SIDE_BY_SIDE. */
	public TwoPlayerLayout twoPlayerLayout = TwoPlayerLayout.STACKED;
	/** What guests were called before profiles existed. Only read to create the first profiles. */
	public String[] guestNames = {"Player2", "Player3", "Player4"};
	/** When the world has cheats enabled, guests may use commands too. */
	public boolean guestsInheritCheats = true;
	/** Full-tilt right stick turn speed, degrees per second. */
	public float lookSpeedYaw = 280.0F;
	public float lookSpeedPitch = 190.0F;
	public boolean invertLookY = false;
	public float stickDeadzone = 0.16F;
	/** Full-tilt menu cursor speed, GUI pixels per second. */
	public float cursorSpeed = 300.0F;
	public boolean rumble = true;
	public boolean showJoinHint = true;

	/** The values a setting accepts, both from its slider and from the file. */
	public record Range(float min, float max) {
		float clamp(final float value, final float fallback) {
			return Float.isNaN(value) ? fallback : Math.clamp(value, this.min, this.max);
		}
	}

	public static CouchConfig get() {
		return instance;
	}

	public static void load() {
		instance = read(ConfigFiles.path(FILE_NAME));
	}

	public static boolean save() {
		return instance.write(ConfigFiles.path(FILE_NAME));
	}

	/** Reads {@code path}, creating it if it doesn't exist. A file that can't be read is left as it is. */
	static CouchConfig read(final Path path) {
		CouchConfig config = new CouchConfig();
		if (Files.notExists(path)) {
			ConfigFiles.write(path, ConfigFiles.GSON.toJsonTree(config));
			return config;
		}

		try (Reader reader = Files.newBufferedReader(path)) {
			CouchConfig loaded = ConfigFiles.GSON.fromJson(reader, CouchConfig.class);
			if (loaded != null) {
				config = loaded;
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("[Couchcraft] Could not read {}, using the default settings", path, e);
			ConfigFiles.backUp(path);
		}

		config.normalize();
		return config;
	}

	boolean write(final Path path) {
		if (ConfigFiles.write(path, ConfigFiles.GSON.toJsonTree(this))) {
			return true;
		}

		// Widgets in another player's open settings screen still hold this instance.
		CouchConfig saved = Files.notExists(path) ? new CouchConfig() : read(path);
		this.twoPlayerLayout = saved.twoPlayerLayout;
		this.guestNames = saved.guestNames;
		this.guestsInheritCheats = saved.guestsInheritCheats;
		this.lookSpeedYaw = saved.lookSpeedYaw;
		this.lookSpeedPitch = saved.lookSpeedPitch;
		this.invertLookY = saved.invertLookY;
		this.stickDeadzone = saved.stickDeadzone;
		this.cursorSpeed = saved.cursorSpeed;
		this.rumble = saved.rumble;
		this.showJoinHint = saved.showJoinHint;
		return false;
	}

	/** Replaces what someone editing the file by hand can get wrong: nulls, unknown names and numbers out of range. */
	private void normalize() {
		CouchConfig defaults = new CouchConfig();
		if (this.twoPlayerLayout == null) {
			this.twoPlayerLayout = defaults.twoPlayerLayout;
		}

		if (this.guestNames == null) {
			this.guestNames = defaults.guestNames;
		}

		this.lookSpeedYaw = LOOK_SPEED_YAW.clamp(this.lookSpeedYaw, defaults.lookSpeedYaw);
		this.lookSpeedPitch = LOOK_SPEED_PITCH.clamp(this.lookSpeedPitch, defaults.lookSpeedPitch);
		this.stickDeadzone = STICK_DEADZONE.clamp(this.stickDeadzone, defaults.stickDeadzone);
		this.cursorSpeed = CURSOR_SPEED.clamp(this.cursorSpeed, defaults.cursorSpeed);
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
