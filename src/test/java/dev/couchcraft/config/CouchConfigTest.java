package dev.couchcraft.config;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.context.TwoPlayerLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CouchConfigTest {
	private static final CouchConfig DEFAULTS = new CouchConfig();

	@TempDir
	private Path directory;
	private Path file;

	@BeforeEach
	void chooseFile() {
		this.file = this.directory.resolve("couchcraft.json");
	}

	private CouchConfig read(final String json) throws IOException {
		Files.writeString(this.file, json);
		return CouchConfig.read(this.file);
	}

	@Test
	void missingFileIsCreatedWithTheDefaults() {
		CouchConfig.read(this.file);

		assertEquals(DEFAULTS.controls.lookSpeedYaw, CouchConfig.read(this.file).controls.lookSpeedYaw);
		assertTrue(Files.exists(this.file));
	}

	@Test
	void savedSettingsAreReadBack() {
		CouchConfig config = new CouchConfig();
		config.twoPlayerLayout = TwoPlayerLayout.SIDE_BY_SIDE;
		config.controls.stickDeadzone = 0.25F;
		config.controls.rumble = false;
		config.padsInBackground = false;
		config.askWhoPlays = true;
		config.whoPlays = new UUID(0L, 1L);
		config.write(this.file);

		CouchConfig read = CouchConfig.read(this.file);

		assertEquals(TwoPlayerLayout.SIDE_BY_SIDE, read.twoPlayerLayout);
		assertEquals(0.25F, read.controls.stickDeadzone);
		assertFalse(read.controls.rumble);
		assertFalse(read.padsInBackground);
		assertTrue(read.askWhoPlays);
		assertEquals(new UUID(0L, 1L), read.whoPlays);
	}

	@Test
	void unreadableFileIsKeptAndCopied() throws IOException {
		String truncated = "{\"stickDeadzone\": 0.3, \"rumb";

		CouchConfig config = this.read(truncated);

		assertEquals(DEFAULTS.controls.stickDeadzone, config.controls.stickDeadzone);
		assertEquals(truncated, Files.readString(this.file));
		assertEquals(truncated, Files.readString(this.directory.resolve("couchcraft.broken.json")));
	}

	@Test
	void missingSettingsUseTheDefaults() throws IOException {
		CouchConfig config = this.read("{\"rumble\": false}");

		assertFalse(config.controls.rumble);
		assertEquals(DEFAULTS.controls.cursorSpeed, config.controls.cursorSpeed);
	}

	@Test
	void controlsAreReadFromWhereEarlierVersionsSavedThem() throws IOException {
		CouchConfig config = this.read("{\"lookSpeedYaw\": 330, \"rumble\": false, \"showJoinHint\": false}");

		assertEquals(330.0F, config.controls.lookSpeedYaw);
		assertFalse(config.controls.rumble);
		assertFalse(config.showJoinHint);
	}

	@Test
	void nullsAndUnknownNamesUseTheDefaults() throws IOException {
		CouchConfig config = this.read("{\"twoPlayerLayout\": \"DIAGONAL\", \"guestNames\": null, \"controls\": null}");

		assertEquals(DEFAULTS.twoPlayerLayout, config.twoPlayerLayout);
		assertArrayEquals(DEFAULTS.guestNames, config.guestNames);
		assertTrue(DEFAULTS.controls.isSameAs(config.controls));
	}

	@Test
	void numbersAreLimitedToTheRangeOfTheirSlider() throws IOException {
		CouchConfig config = this.read("{\"controls\": {\"stickDeadzone\": -0.1, \"lookSpeedYaw\": 9000, \"cursorSpeed\": NaN}}");

		assertEquals(ControlSettings.STICK_DEADZONE.min(), config.controls.stickDeadzone);
		assertEquals(ControlSettings.LOOK_SPEED_YAW.max(), config.controls.lookSpeedYaw);
		assertEquals(DEFAULTS.controls.cursorSpeed, config.controls.cursorSpeed);
	}

	@Test
	void defaultsAreInsideTheirRanges() {
		assertEquals(DEFAULTS.controls.lookSpeedYaw, ControlSettings.LOOK_SPEED_YAW.clamp(DEFAULTS.controls.lookSpeedYaw, 0.0F));
		assertEquals(DEFAULTS.controls.lookSpeedPitch, ControlSettings.LOOK_SPEED_PITCH.clamp(DEFAULTS.controls.lookSpeedPitch, 0.0F));
		assertEquals(DEFAULTS.controls.stickDeadzone, ControlSettings.STICK_DEADZONE.clamp(DEFAULTS.controls.stickDeadzone, 0.0F));
		assertEquals(DEFAULTS.controls.cursorSpeed, ControlSettings.CURSOR_SPEED.clamp(DEFAULTS.controls.cursorSpeed, 0.0F));
	}

	@Test
	void failedSettingsSaveRestoresTheLastValuesAndCanBeRetried() throws IOException {
		CouchConfig config = this.read("{\"rumble\": false, \"lookSpeedYaw\": 330}");
		Path obstacle = Files.createDirectory(this.directory.resolve("couchcraft.json.tmp"));
		config.controls.rumble = true;
		config.controls.lookSpeedYaw = 400;
		config.write(this.file);
		assertFalse(config.controls.rumble);
		assertEquals(330, config.controls.lookSpeedYaw);
		Files.delete(obstacle);
		config.controls.rumble = true;
		config.write(this.file);
		assertTrue(CouchConfig.read(this.file).controls.rumble);
	}
}
