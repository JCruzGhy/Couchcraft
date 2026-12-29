package dev.couchcraft.tools;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DeployModTest {
	private static final String NEW_JAR = "couchcraft-0.3.0.jar";

	@TempDir
	private Path directory;
	private Path mods;
	private Path newJar;

	@BeforeEach
	void build() throws IOException {
		this.mods = Files.createDirectory(this.directory.resolve("mods"));
		this.newJar = mod(Files.createDirectory(this.directory.resolve("libs")).resolve(NEW_JAR), "couchcraft", "0.3.0");
	}

	private static Path mod(final Path jar, final String id, final String version) throws IOException {
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(jar))) {
			zip.putNextEntry(new ZipEntry("fabric.mod.json"));
			zip.write(("{\"id\": \"" + id + "\", \"version\": \"" + version + "\"}").getBytes(StandardCharsets.UTF_8));
		}

		return jar;
	}

	private Set<String> installed() throws IOException {
		try (Stream<Path> files = Files.list(this.mods)) {
			return files.map(file -> file.getFileName().toString()).collect(Collectors.toSet());
		}
	}

	@Test
	void olderVersionsAreReplaced() throws IOException {
		mod(this.mods.resolve("couchcraft-0.1.0.jar"), "couchcraft", "0.1.0");
		mod(this.mods.resolve("renamed by hand.jar"), "couchcraft", "0.3.0-alpha");

		DeployMod.deploy(this.newJar, this.mods);

		assertEquals(Set.of(NEW_JAR), this.installed());
		assertArrayEquals(Files.readAllBytes(this.newJar), Files.readAllBytes(this.mods.resolve(NEW_JAR)));
	}

	@Test
	void otherModsAreKeptWhateverTheirName() throws IOException {
		mod(this.mods.resolve("couchcraft-addon.jar"), "couchcraft-addon", "0.1.0");
		Files.writeString(this.mods.resolve("couchcraft-notes.jar"), "not a jar");

		DeployMod.deploy(this.newJar, this.mods);

		assertEquals(Set.of(NEW_JAR, "couchcraft-addon.jar", "couchcraft-notes.jar"), this.installed());
	}

	@Test
	void newerVersionsAreKept() throws IOException {
		mod(this.mods.resolve("couchcraft-0.4.0.jar"), "couchcraft", "0.4.0");

		DeployMod.deploy(this.newJar, this.mods);

		assertEquals(Set.of(NEW_JAR, "couchcraft-0.4.0.jar"), this.installed());
	}

	@Test
	void aFilenameCollisionNeverOverwritesAnUnknownModOrANewerVersion() throws IOException {
		Path target = this.mods.resolve(NEW_JAR);
		this.assertKept(mod(target, "other", "0.1.0"));
		this.assertKept(mod(target, "couchcraft", "0.4.0"));
		this.assertKept(Files.writeString(target, "not a mod"));
	}

	private void assertKept(final Path target) throws IOException {
		byte[] original = Files.readAllBytes(target);
		assertThrows(IOException.class, () -> DeployMod.deploy(this.newJar, this.mods));
		assertArrayEquals(original, Files.readAllBytes(target));
	}

	@Test
	void aMissingFolderIsNotCreated() {
		Path missing = this.directory.resolve("null/mods");

		assertThrows(IOException.class, () -> DeployMod.deploy(this.newJar, missing));
		assertTrue(Files.notExists(missing));
	}
}
