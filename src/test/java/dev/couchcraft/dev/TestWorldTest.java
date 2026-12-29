package dev.couchcraft.dev;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestWorldTest {
	@Test
	void scriptsCanOnlyReopenTheirOwnWorlds(@TempDir final Path folder) throws IOException {
		Files.writeString(folder.resolve("level.dat"), "ordinary world");
		assertFalse(TestWorld.canOpen(folder, false));
		assertFalse(TestWorld.canOpen(folder, true));

		Path marker = folder.resolve("couchcraft-arena.properties");
		Files.writeString(marker, "x=1\ny=2");
		assertFalse(TestWorld.canOpen(folder, true));
		Files.writeString(marker, "x=1\ny=2\nz=3");
		assertTrue(TestWorld.canOpen(folder, true));
		assertFalse(TestWorld.canOpen(folder, false));

		Files.writeString(marker, "suite=session");
		assertTrue(TestWorld.canOpen(folder, false));
		assertFalse(TestWorld.canOpen(folder, true));
	}
}
