package dev.couchcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadButton;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class ControlSettingsTest {
	private final ControlSettings controls = new ControlSettings();

	private static ControlSettings read(final String json) {
		ControlSettings controls = ConfigFiles.GSON.fromJson(json, ControlSettings.class);
		controls.normalize();
		return controls;
	}

	private static long differentButtons(final ControlSettings controls) {
		return Arrays.stream(PadAction.values()).map(controls::button).distinct().count();
	}

	@Test
	void everyActionStartsWithItsOwnButton() {
		assertEquals(PadAction.values().length, differentButtons(this.controls));
		assertTrue(Arrays.stream(PadAction.values()).allMatch(action -> action.defaultButton().isAssignable()));
	}

	@Test
	void takingTheButtonOfAnotherActionSwapsThem() {
		this.controls.assign(PadAction.JUMP, PadButton.B);

		assertEquals(PadButton.B, this.controls.button(PadAction.JUMP));
		assertEquals(PadButton.A, this.controls.button(PadAction.DROP));
	}

	@Test
	void swappingBackLeavesEverythingAsItWas() {
		this.controls.assign(PadAction.JUMP, PadButton.DPAD_LEFT);
		this.controls.assign(PadAction.JUMP, PadButton.A);

		assertTrue(this.controls.isSameAs(new ControlSettings()));
	}

	@Test
	void savedButtonsAreReadBack() {
		this.controls.assign(PadAction.JUMP, PadButton.B);
		this.controls.assign(PadAction.ATTACK, PadButton.X);
		this.controls.assign(PadAction.SNEAK, PadButton.DPAD_LEFT);

		ControlSettings read = read(ConfigFiles.GSON.toJson(this.controls));

		assertTrue(this.controls.isSameAs(read));
		assertFalse(read.isSameAs(new ControlSettings()));
	}

	@Test
	void buttonsWrittenByHandNeverLeaveAnActionWithoutOne() {
		ControlSettings read = read("{\"buttons\": {\"JUMP\": \"START\", \"USE\": \"TURBO\", \"ATTACK\": \"X\", \"PICK\": \"X\", \"FLY\": \"A\"}}");

		assertEquals(PadButton.A, read.button(PadAction.JUMP));
		assertEquals(PadButton.LT, read.button(PadAction.USE));
		assertEquals(PadAction.values().length, differentButtons(read));
	}

	@Test
	void missingButtonsAreTheDefaultOnes() {
		assertTrue(read("{\"buttons\": null}").isSameAs(this.controls));
		assertTrue(read("{}").isSameAs(this.controls));
	}
}
