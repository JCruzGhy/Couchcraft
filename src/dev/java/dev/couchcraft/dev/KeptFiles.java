package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

/** Settings that a script changes, and that have to be as they were for the next one. */
final class KeptFiles {
	private static final Logger LOGGER = LogUtils.getLogger();

	private KeptFiles() {
	}

	/**
	 * Closing the game, at the end or halfway, puts them back.
	 *
	 * @param name a file or a folder of the game's
	 */
	static void restoreOnExit(final String name) {
		Path place = Minecraft.getInstance().gameDirectory.toPath().resolve(name);
		try {
			Map<Path, byte[]> before = new HashMap<>();
			for (Path file : filesIn(place)) {
				before.put(file, Files.readAllBytes(file));
			}

			Runtime.getRuntime().addShutdownHook(new Thread(() -> before.forEach(KeptFiles::write), "couchcraft-dev-files"));
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft/dev] Could not read {}; what the script changes will stay", place, e);
		}
	}

	private static List<Path> filesIn(final Path place) throws IOException {
		try (Stream<Path> files = Files.walk(place)) {
			return files.filter(Files::isRegularFile).toList();
		}
	}

	private static void write(final Path file, final byte[] content) {
		try {
			Files.write(file, content);
		} catch (IOException e) {
			LOGGER.warn("[Couchcraft/dev] Could not restore {}", file, e);
		}
	}
}
