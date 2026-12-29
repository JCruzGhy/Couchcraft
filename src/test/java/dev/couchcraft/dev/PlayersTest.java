package dev.couchcraft.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.couchcraft.profile.Profiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayersTest {
	@Test
	void failedProfileCreationStopsTheStep(@TempDir final Path folder) throws IOException {
		Profiles profiles = new Profiles(folder.resolve("profiles.json"), "Host");
		Files.createDirectory(folder.resolve("profiles.json.tmp"));
		assertThrows(IllegalStateException.class, () -> Players.ensureProfiles(profiles, 4));
		assertEquals(3, profiles.all().size());
	}
}
