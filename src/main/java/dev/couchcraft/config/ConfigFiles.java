package dev.couchcraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

/** Writes the files in {@code config/} without ever losing what was in them. */
public final class ConfigFiles {
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Logger LOGGER = LogUtils.getLogger();

	private ConfigFiles() {
	}

	public static Path path(final String name) {
		return FabricLoader.getInstance().getConfigDir().resolve(name);
	}

	/** Replaces {@code path} in one step: if the game dies halfway, the old file is still whole. */
	public static boolean write(final Path path, final JsonElement json) {
		Path temp = path.resolveSibling(path.getFileName() + ".tmp");
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(temp, GSON.toJson(json));
			Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			return true;
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft] Could not save {}", path, e);
			return false;
		}
	}

	/** Copies a file with invalid content to {@code <name>.broken.json}, because the next save replaces the original. */
	public static void backUp(final Path path) {
		Path backup = path.resolveSibling(path.getFileName().toString().replace(".json", ".broken.json"));
		try {
			Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
			LOGGER.warn("[Couchcraft] {} has invalid content; a copy is in {}", path, backup);
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft] {} has invalid content and could not be copied", path, e);
		}
	}
}
