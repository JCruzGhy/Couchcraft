package dev.couchcraft.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;

/**
 * A world that several people open, and that always asks who is going to play. It says so itself, in {@code couchcraft.json} in its folder,
 * so it is still true in a copy or in another installation.
 */
public final class SharedWorld {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String FILE_NAME = "couchcraft.json";
	private static final String SHARED = "askWhoPlays";

	private SharedWorld() {
	}

	/** @param world its folder */
	public static boolean isMarked(final Path world) {
		Path file = world.resolve(FILE_NAME);
		if (Files.notExists(file)) {
			return false;
		}

		try (Reader reader = Files.newBufferedReader(file)) {
			return JsonParser.parseReader(reader).getAsJsonObject().get(SHARED).getAsBoolean();
		} catch (IOException | RuntimeException e) {
			// Only shared worlds have the file, and asking for nothing does less harm than playing as someone else.
			LOGGER.warn("[Couchcraft] Could not read {}, so it asks who plays", file, e);
			return true;
		}
	}

	/** Whether it could be saved. */
	public static boolean mark(final Path world, final boolean shared) {
		JsonObject json = new JsonObject();
		json.addProperty(SHARED, shared);
		return ConfigFiles.write(world.resolve(FILE_NAME), json);
	}
}
