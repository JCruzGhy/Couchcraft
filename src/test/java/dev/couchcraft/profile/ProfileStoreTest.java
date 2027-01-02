package dev.couchcraft.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.config.CouchConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.players.NameAndId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProfileStoreTest {
	private static final UUID ANA = new UUID(0L, 1L);
	private static final UUID BEN = new UUID(0L, 2L);

	@TempDir
	private Path directory;
	private Path file;
	private Path backup;

	@BeforeEach
	void chooseFile() {
		this.file = this.directory.resolve("couchcraft-profiles.json");
		this.backup = this.directory.resolve("couchcraft-profiles.broken.json");
	}

	private List<Profile> read(final String... entries) throws IOException {
		Files.writeString(this.file, "{\"profiles\": [" + String.join(",", entries) + "]}");
		return ProfileStore.read(this.file);
	}

	private static String entry(final Object id, final String name) {
		return "{\"id\": \"" + id + "\", \"name\": \"" + name + "\"}";
	}

	private static List<String> names(final List<Profile> profiles) {
		return profiles.stream().map(Profile::name).toList();
	}

	@Test
	void savedProfilesAreReadBack() {
		Profile ana = new Profile(ANA, "Ana");
		ana.lastDevice = "pad-1";
		ana.lastPlayed = 42L;
		ana.skin = "slim/alex";
		ProfileStore.write(this.file, List.of(ana));

		Profile read = ProfileStore.read(this.file).getFirst();

		assertEquals(ANA, read.id());
		assertEquals("Ana", read.name());
		assertEquals("pad-1", read.lastDevice());
		assertEquals(42L, read.lastPlayed());
		assertEquals("slim/alex", read.skin());
	}

	@Test
	void theSkinOfTheAccountIsReadBack() {
		Profile account = Profile.ofAccount(new NameAndId(ANA, "Ana"));
		account.skin = "ana.png";
		ProfileStore.write(this.file, List.of(account));

		assertEquals("ana.png", ProfileStore.read(this.file).getFirst().skin());
	}

	/** As every file before 0.8.4. */
	@Test
	void anAccountThatHasNotChosenASkinHasItsOwn() throws IOException {
		Files.writeString(this.file, "{\"profiles\": [], \"account\": " + entry(ANA, "Ana") + "}");

		Profile account = ProfileStore.read(this.file).getFirst();

		assertTrue(account.isAccount());
		assertNull(account.skin());
	}

	/** Those saved by earlier versions don't say it. */
	@Test
	void whoeverHasSeenTheControllerIsRemembered() throws IOException {
		assertFalse(this.read(entry(ANA, "Ana")).getFirst().knowsController());

		Profile ana = new Profile(ANA, "Ana");
		ana.knowsController = true;
		ProfileStore.write(this.file, List.of(ana));
		assertTrue(ProfileStore.read(this.file).getFirst().knowsController());
	}

	@Test
	void anInvalidProfileDoesNotAffectTheOthers() throws IOException {
		List<Profile> profiles = this.read(entry(ANA, "Ana"), entry("not-an-id", "Eve"), "null", entry(BEN, "Ben"));

		assertEquals(List.of("Ana", "Ben"), names(profiles));
		assertEquals(Files.readString(this.file), Files.readString(this.backup));
	}

	/** Losing the profile would lose the way back to its saves. */
	@Test
	void controlsThatCannotBeReadDoNotTakeTheProfileWithThem() throws IOException {
		String broken = "{\"id\": \"" + ANA + "\", \"name\": \"Ana\", \"controls\": {\"rumble\": []}}";

		Profile ana = this.read(broken).getFirst();

		assertEquals("Ana", ana.name());
		assertNull(ana.controls);
	}

	@Test
	void repeatedIdsAndNamesAreReadOnce() throws IOException {
		assertEquals(List.of("Ana"), names(this.read(entry(ANA, "Ana"), entry(ANA, "Player2"), entry(BEN, "ANA"))));
	}

	@Test
	void deletingEveryProfileDoesNotBringTheOldGuestsBack() throws IOException {
		assertEquals(List.of(), this.read());
		assertTrue(Files.notExists(this.backup));
	}

	@Test
	void anUnreadableFileIsKeptAndCopied() throws IOException {
		String truncated = "{\"profiles\": [" + entry(ANA, "Ana");
		Files.writeString(this.file, truncated);

		assertNull(ProfileStore.read(this.file));
		assertEquals(truncated, Files.readString(this.file));
		assertEquals(truncated, Files.readString(this.backup));
	}

	@Test
	void theAccountIsKeptApartSoAProfileCanHaveItsName() {
		Profile account = Profile.ofAccount(new NameAndId(BEN, "Ana"));
		account.lastDevice = "pad-1";
		ProfileStore.write(this.file, List.of(account, new Profile(ANA, "Ana")));

		List<Profile> read = ProfileStore.read(this.file);

		assertEquals(List.of(ANA, BEN), read.stream().map(Profile::id).toList());
		assertFalse(read.getFirst().isAccount());
		assertTrue(read.getLast().isAccount());
		assertEquals("pad-1", read.getLast().lastDevice());
	}

	@Test
	void oldGuestsKeepTheirIds() {
		List<Profile> guests = ProfileStore.oldGuests(new CouchConfig(), "Host");

		assertEquals(List.of("Player2", "Player3", "Player4"), names(guests));
		assertEquals(UUIDUtil.createOfflinePlayerUUID("Player2"), guests.getFirst().id());
	}

	@Test
	void anOldGuestWithTheNameOfTheHostWasCalledGuest() {
		assertEquals(List.of("Guest2", "Player3", "Player4"), names(ProfileStore.oldGuests(new CouchConfig(), "player2")));
	}

	@Test
	void oldGuestsWithTheSameNameWereOnePlayer() {
		CouchConfig config = new CouchConfig();
		config.guestNames = new String[]{"Ana", "Ana", "Ben"};

		assertEquals(List.of("Ana", "Ben"), names(ProfileStore.oldGuests(config, "Host")));
	}
}
