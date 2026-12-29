package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProfileChangesTest {
	@Test
	void aProfileTakenWhileTheEditorWasOpenCannotBeChanged(@TempDir final Path directory) {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, "Host");
		Profile profile = profiles.create("Steve");
		PlayerContext guest = PlayerContexts.player(1);
		guest.profile = profile;
		Couch.add(guest);
		try {
			assertNotNull(profiles.delete(profile));
			assertNotNull(profiles.rename(profile, "Alex"));
			assertTrue(profiles.all().contains(profile));
			assertEquals("Steve", profile.name());
			assertEquals(profile.id(), new Profiles(path, "Host").all().getFirst().id());
		} finally {
			Couch.remove(guest);
		}
	}

	@Test
	void aDeletedProfileCannotBeUsedFromAnOldPickerEvenAfterRecreation(@TempDir final Path directory) {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), "Host");
		Profile original = profiles.create("Steve");
		assertNull(profiles.delete(original));
		Profile replacement = profiles.create("Steve");
		assertEquals(original.id(), replacement.id());
		assertNotNull(profiles.unavailable(original));
		assertNotNull(profiles.rename(original, "Sam"));
		assertNotNull(profiles.delete(original));
		assertNull(profiles.unavailable(replacement));
	}

	@Test
	void aFailedWriteLeavesTheLastSavedProfilesInMemoryAndOnDisk(@TempDir final Path directory) throws IOException {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, "Host");
		Profile steve = profiles.create("Steve");
		String saved = Files.readString(path);
		Path obstacle = Files.createDirectory(directory.resolve("profiles.json.tmp"));

		assertNull(profiles.create("Alex"));
		assertNotNull(profiles.rename(steve, "Sam"));
		assertNotNull(profiles.delete(steve));
		profiles.markPlayed(steve, "pad-1");
		assertNull(steve.lastDevice());
		assertTrue(profiles.all().contains(steve));
		assertEquals("Steve", steve.name());
		assertEquals(4, profiles.all().size());
		assertEquals(saved, Files.readString(path));

		Files.delete(obstacle);
		assertNull(profiles.rename(steve, "Sam"));
		assertEquals("Sam", new Profiles(path, "Host").all().getFirst().name());
	}

	@Test
	void corruptFileRecoversTheLatestValidIdentityAndKeepsAnOlderCopy(@TempDir final Path directory) throws IOException {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, "Host");
		Profile steve = profiles.create("Steve");
		assertNull(profiles.rename(steve, "Sam"));
		Files.writeString(path, "{");
		Profile recovered = new Profiles(path, "Host").all().getFirst();
		assertEquals(steve.id(), recovered.id());
		assertEquals("Sam", recovered.name());
		assertEquals("{", Files.readString(directory.resolve("profiles.broken.json")));

		Files.writeString(directory.resolve("profiles.backup.json"), "{");
		Profile previous = new Profiles(path, "Host").all().getFirst();
		assertEquals(steve.id(), previous.id());
		assertEquals("Steve", previous.name());
	}
}
