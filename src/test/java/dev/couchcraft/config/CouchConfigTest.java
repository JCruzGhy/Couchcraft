package dev.couchcraft.config;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.context.TwoPlayerLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

		assertEquals(DEFAULTS.lookSpeedYaw, CouchConfig.read(this.file).lookSpeedYaw);
		assertTrue(Files.exists(this.file));
	}

	@Test
	void savedSettingsAreReadBack() {
		CouchConfig config = new CouchConfig();
		config.twoPlayerLayout = TwoPlayerLayout.SIDE_BY_SIDE;
		config.stickDeadzone = 0.25F;
		config.rumble = false;
		config.write(this.file);

		CouchConfig read = CouchConfig.read(this.file);

		assertEquals(TwoPlayerLayout.SIDE_BY_SIDE, read.twoPlayerLayout);
		assertEquals(0.25F, read.stickDeadzone);
		assertFalse(read.rumble);
	}

	@Test
	void unreadableFileIsKeptAndCopied() throws IOException {
		String truncated = "{\"stickDeadzone\": 0.3, \"rumb";

		CouchConfig config = this.read(truncated);

		assertEquals(DEFAULTS.stickDeadzone, config.stickDeadzone);
		assertEquals(truncated, Files.readString(this.file));
		assertEquals(truncated, Files.readString(this.directory.resolve("couchcraft.broken.json")));
	}

	@Test
	void missingSettingsUseTheDefaults() throws IOException {
		CouchConfig config = this.read("{\"rumble\": false}");

		assertFalse(config.rumble);
		assertEquals(DEFAULTS.cursorSpeed, config.cursorSpeed);
	}

	@Test
	void nullsAndUnknownNamesUseTheDefaults() throws IOException {
		CouchConfig config = this.read("{\"twoPlayerLayout\": \"DIAGONAL\", \"guestNames\": null}");

		assertEquals(DEFAULTS.twoPlayerLayout, config.twoPlayerLayout);
		assertArrayEquals(DEFAULTS.guestNames, config.guestNames);
	}

	@Test
	void numbersAreLimitedToTheRangeOfTheirSlider() throws IOException {
		CouchConfig config = this.read("{\"stickDeadzone\": -0.1, \"lookSpeedYaw\": 9000, \"cursorSpeed\": NaN}");

		assertEquals(CouchConfig.STICK_DEADZONE.min(), config.stickDeadzone);
		assertEquals(CouchConfig.LOOK_SPEED_YAW.max(), config.lookSpeedYaw);
		assertEquals(DEFAULTS.cursorSpeed, config.cursorSpeed);
	}

	@Test
	void defaultsAreInsideTheirRanges() {
		assertEquals(DEFAULTS.lookSpeedYaw, CouchConfig.LOOK_SPEED_YAW.clamp(DEFAULTS.lookSpeedYaw, 0.0F));
		assertEquals(DEFAULTS.lookSpeedPitch, CouchConfig.LOOK_SPEED_PITCH.clamp(DEFAULTS.lookSpeedPitch, 0.0F));
		assertEquals(DEFAULTS.stickDeadzone, CouchConfig.STICK_DEADZONE.clamp(DEFAULTS.stickDeadzone, 0.0F));
		assertEquals(DEFAULTS.cursorSpeed, CouchConfig.CURSOR_SPEED.clamp(DEFAULTS.cursorSpeed, 0.0F));
	}

	@Test
	void failedSettingsSaveRestoresTheLastValuesAndCanBeRetried() throws IOException {
		CouchConfig config = this.read("{\"rumble\": false, \"lookSpeedYaw\": 330}");
		Path obstacle = Files.createDirectory(this.directory.resolve("couchcraft.json.tmp"));
		config.rumble = true;
		config.lookSpeedYaw = 400;
		config.write(this.file);
		assertFalse(config.rumble);
		assertEquals(330, config.lookSpeedYaw);
		Files.delete(obstacle);
		config.rumble = true;
		config.write(this.file);
		assertTrue(CouchConfig.read(this.file).rumble);
	}
}
