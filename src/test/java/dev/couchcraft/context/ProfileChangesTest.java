package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.profile.PlayerColor;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.players.NameAndId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProfileChangesTest {
	private static final NameAndId HOST = new NameAndId(new UUID(0L, 1L), "Host");

	@Test
	void editingAgainDoesNotChangeTheSavedControls(@TempDir final Path directory) throws IOException {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);
		Profile profile = profiles.create("Steve");
		ControlSettings editor = new ControlSettings();
		editor.rumble = false;
		assertNull(profiles.changeControls(profile, editor));

		editor.swapSticks = true;
		assertFalse(profile.controls().swapSticks);
		Files.createDirectory(directory.resolve("profiles.json.tmp"));
		assertNotNull(profiles.changeControls(profile, editor));
		assertFalse(profile.controls().swapSticks);
		assertFalse(profile.controls().rumble);
	}

	@Test
	void aFailedWriteDoesNotMarkTheGuideAsSaved(@TempDir final Path directory) throws IOException {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);
		Profile profile = profiles.create("Steve");
		Files.createDirectory(directory.resolve("profiles.json.tmp"));
		assertNotNull(profiles.markKnowsController(profile));
		assertFalse(profile.knowsController());
		Files.delete(directory.resolve("profiles.json.tmp"));
		assertNull(profiles.markKnowsController(profile));
		assertTrue(profile.knowsController());
	}

	@Test
	void aProfileTakenWhileTheEditorWasOpenCannotBeChanged(@TempDir final Path directory) {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);
		Profile profile = profiles.create("Steve");
		PlayerContext guest = PlayerContexts.player(1);
		guest.take(profile);
		Couch.add(guest);
		try {
			assertNotNull(profiles.unavailable(profile));
			assertNotNull(profiles.delete(profile));
			assertNotNull(profiles.rename(profile, "Alex"));
			assertTrue(profiles.all().contains(profile));
			assertEquals("Steve", profile.name());
			assertEquals(profile.id(), new Profiles(path, HOST).all().getFirst().id());
		} finally {
			Couch.remove(guest);
		}
	}

	@Test
	void aDeletedProfileCannotBeUsedFromAnOldPickerEvenAfterRecreation(@TempDir final Path directory) {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);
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
	void theAccountIsAlwaysAProfileWithTheNameItHasNow(@TempDir final Path directory) {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);
		profiles.markPlayed(profiles.account(), "pad-1");

		Profile renamed = new Profiles(path, new NameAndId(HOST.id(), "Renamed")).account();
		assertEquals("Renamed", renamed.name());
		assertEquals("pad-1", renamed.lastDevice());

		Profiles others = new Profiles(path, new NameAndId(new UUID(0L, 2L), "Another"));
		assertNull(others.account().lastDevice());
		assertEquals(1L, others.all().stream().filter(Profile::isAccount).count());
	}

	@Test
	void everyProfileHasItsOwnColorAndKeepsIt(@TempDir final Path directory) {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);
		assertEquals(PlayerColor.YELLOW, profiles.account().color());
		assertEquals(4L, profiles.all().stream().map(Profile::color).distinct().count());

		Profile steve = profiles.create("Steve");
		assertEquals(PlayerColor.PURPLE, steve.color());
		assertNull(profiles.changeColor(steve, PlayerColor.PINK));
		assertEquals(PlayerColor.PINK, find(new Profiles(path, HOST).all(), steve).color());
	}

	@Test
	void theAccountCanChangeItsSkinAndGoBackToItsOwn(@TempDir final Path directory) {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);

		assertNull(profiles.changeSkin(profiles.account(), "slim/alex"));
		assertEquals("slim/alex", new Profiles(path, HOST).account().skin());

		assertNull(profiles.changeSkin(profiles.account(), null));
		assertNull(profiles.account().skin());
		assertNull(new Profiles(path, HOST).account().skin());
	}

	@Test
	void onlyWhoeverPlaysWithANewProfileIsShownTheController(@TempDir final Path directory) {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);

		assertTrue(profiles.account().knowsController());
		assertFalse(profiles.create("Steve").knowsController());
	}

	@Test
	void nobodyElseCanBeCalledLikeTheAccount(@TempDir final Path directory) {
		assertNull(new Profiles(directory.resolve("profiles.json"), HOST).create("host"));
	}

	@Test
	void aControllerIsOfferedItsProfileAlsoFromAnotherPlace(@TempDir final Path directory) {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);
		Profile steve = profiles.create("Steve");
		Profile alex = profiles.create("Alex");
		profiles.markPlayed(steve, "usb:2dc8:310a:XInput#0");
		profiles.markPlayed(alex, "usb:045e:028e:XInput#1");
		assertSame(steve, profiles.suggestFor("usb:2dc8:310a:XInput#1"));
		assertSame(alex, profiles.suggestFor("usb:045e:028e:XInput#0"));

		Profile sam = profiles.create("Sam");
		profiles.markPlayed(sam, "usb:2dc8:310a:XInput#2");
		assertSame(steve, profiles.suggestFor("usb:2dc8:310a:XInput#0"));
		assertSame(sam, profiles.suggestFor("usb:2dc8:310a:XInput#2"));
	}

	@Test
	void aFailedWriteLeavesTheLastSavedProfilesInMemoryAndOnDisk(@TempDir final Path directory) throws IOException {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);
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
		assertEquals(5, profiles.all().size());
		assertEquals(saved, Files.readString(path));

		Files.delete(obstacle);
		assertNull(profiles.rename(steve, "Sam"));
		assertEquals("Sam", new Profiles(path, HOST).all().getFirst().name());
	}

	@Test
	void eachProfileKeepsItsOwnControls(@TempDir final Path directory) {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);
		Profile steve = profiles.create("Steve");
		Profile alex = profiles.create("Alex");
		ControlSettings slow = new ControlSettings();
		slow.lookSpeedYaw = 100.0F;
		slow.swapSticks = true;
		ControlSettings still = new ControlSettings();
		still.rumble = false;

		assertNull(profiles.changeControls(steve, slow));
		assertNull(profiles.changeControls(alex, still));

		List<Profile> read = new Profiles(path, HOST).all();
		assertTrue(slow.isSameAs(find(read, steve).controls()));
		assertTrue(still.isSameAs(find(read, alex).controls()));
	}

	@Test
	void aProfileWithTheControlsOfTheHostFollowsThem(@TempDir final Path directory) {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);
		Profile steve = profiles.create("Steve");
		ControlSettings own = new ControlSettings();
		own.rumble = false;
		profiles.changeControls(steve, own);

		assertNull(profiles.changeControls(steve, new ControlSettings()));

		assertSame(CouchConfig.get().controls, steve.controls());
	}

	@Test
	void controlsThatCouldNotBeSavedAreNotUsed(@TempDir final Path directory) throws IOException {
		Profiles profiles = new Profiles(directory.resolve("profiles.json"), HOST);
		Profile steve = profiles.create("Steve");
		Files.createDirectory(directory.resolve("profiles.json.tmp"));
		ControlSettings own = new ControlSettings();
		own.rumble = false;

		assertNotNull(profiles.changeControls(steve, own));

		assertTrue(steve.controls().rumble);
	}

	private static Profile find(final List<Profile> profiles, final Profile wanted) {
		return profiles.stream().filter(profile -> profile.id().equals(wanted.id())).findFirst().orElseThrow();
	}

	@Test
	void corruptFileRecoversTheLatestValidIdentityAndKeepsAnOlderCopy(@TempDir final Path directory) throws IOException {
		Path path = directory.resolve("profiles.json");
		Profiles profiles = new Profiles(path, HOST);
		Profile steve = profiles.create("Steve");
		assertNull(profiles.rename(steve, "Sam"));
		Files.writeString(path, "{");
		Profile recovered = new Profiles(path, HOST).all().getFirst();
		assertEquals(steve.id(), recovered.id());
		assertEquals("Sam", recovered.name());
		assertEquals("{", Files.readString(directory.resolve("profiles.broken.json")));

		Files.writeString(directory.resolve("profiles.backup.json"), "{");
		Profile previous = new Profiles(path, HOST).all().getFirst();
		assertEquals(steve.id(), previous.id());
		assertEquals("Steve", previous.name());
	}
}
