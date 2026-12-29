package dev.couchcraft.tools;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import org.jspecify.annotations.Nullable;

/** Puts a new build of a mod in a mods folder, in place of the older ones. Used by the {@code deployToPrism} task. */
public final class DeployMod {
	private DeployMod() {
	}

	/** @param args the new jar and the mods folder */
	public static void main(final String[] args) throws IOException {
		deploy(Path.of(args[0]), Path.of(args[1]));
	}

	private record Mod(String id, Version version) {
		boolean isReplacedBy(final Mod newer) {
			return this.id.equals(newer.id) && this.version.compareTo(newer.version) <= 0;
		}
	}

	static void deploy(final Path newJar, final Path folder) throws IOException {
		if (!Files.isDirectory(folder)) {
			throw new NoSuchFileException(folder.toString(), null, "there is no mods folder here");
		}

		Mod newMod = read(newJar);
		if (newMod == null) {
			throw new IOException(newJar + " is not a mod");
		}

		Path installed = folder.resolve(newJar.getFileName());
		if (!Files.notExists(installed)) {
			Mod existing = read(installed);
			if (existing == null || !existing.isReplacedBy(newMod)) {
				throw new IOException("Cannot replace " + installed + ": unknown file, different mod or newer version");
			}
		}

		copy(newJar, installed);
		System.out.println("Installed " + installed);

		try (DirectoryStream<Path> jars = Files.newDirectoryStream(folder, "*.jar")) {
			for (Path jar : jars) {
				Mod mod = Files.isSameFile(jar, installed) ? null : read(jar);
				if (mod == null || !mod.id.equals(newMod.id)) {
					continue;
				}

				if (mod.isReplacedBy(newMod)) {
					Files.delete(jar);
					System.out.println("Removed " + jar.getFileName());
				} else {
					System.out.println("Kept " + jar.getFileName() + ", which is newer: the game will load that one");
				}
			}
		}
	}

	/** The new jar is complete before it gets its name, so a failed copy leaves the installed one working. */
	private static void copy(final Path from, final Path to) throws IOException {
		Path partial = Files.createTempFile(to.getParent(), "couchcraft-", ".part");
		try {
			Files.copy(from, partial, StandardCopyOption.REPLACE_EXISTING);
			Files.move(partial, to, StandardCopyOption.REPLACE_EXISTING);
		} finally {
			Files.deleteIfExists(partial);
		}
	}

	/** Which mod a jar is, going by what is in it and not by its name. Null if that can't be told. */
	private static @Nullable Mod read(final Path jar) {
		try (ZipFile zip = new ZipFile(jar.toFile())) {
			ZipEntry entry = zip.getEntry("fabric.mod.json");
			if (entry == null) {
				return null;
			}

			try (InputStream stream = zip.getInputStream(entry)) {
				JsonObject json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
				return new Mod(json.get("id").getAsString(), Version.parse(json.get("version").getAsString()));
			}
		} catch (IOException | VersionParsingException | JsonParseException | IllegalStateException | NullPointerException e) {
			return null;
		}
	}
}
