package dev.couchcraft.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SharedWorldTest {
	@TempDir
	private Path world;

	@Test
	void aWorldDoesNotAskUntilItIsMarked() {
		assertFalse(SharedWorld.isMarked(this.world));

		assertTrue(SharedWorld.mark(this.world, true));
		assertTrue(SharedWorld.isMarked(this.world));

		assertTrue(SharedWorld.mark(this.world, false));
		assertFalse(SharedWorld.isMarked(this.world));
	}

	/** It could belong to several people, and asking does no harm. */
	@Test
	void aMarkThatCannotBeReadAsks() throws IOException {
		Files.writeString(this.world.resolve("couchcraft.json"), "{");

		assertTrue(SharedWorld.isMarked(this.world));
	}

	@Test
	void aMarkThatCouldNotBeSavedSaysSo() throws IOException {
		Files.createDirectory(this.world.resolve("couchcraft.json.tmp"));

		assertFalse(SharedWorld.mark(this.world, true));
		assertFalse(SharedWorld.isMarked(this.world));
	}
}
