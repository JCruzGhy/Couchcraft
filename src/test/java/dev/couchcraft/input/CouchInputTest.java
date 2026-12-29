package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.world.entity.player.Input;
import org.junit.jupiter.api.Test;

class CouchInputTest {
	private static final Input NOTHING = Input.EMPTY;
	private static final Input SHIFT_KEY = new Input(false, false, false, false, false, true, false);
	private static final Input JUMP_AND_SPRINT_KEYS = new Input(false, false, false, false, true, false, true);

	@Test
	void theStickPressesTheKeysOfItsDirection() {
		assertEquals(new Input(true, false, true, false, false, false, false), CouchInput.withPad(NOTHING, 0.7F, 0.7F, false));
		assertEquals(new Input(false, true, false, true, false, false, false), CouchInput.withPad(NOTHING, -0.7F, -0.7F, false));
	}

	@Test
	void aSlightTiltPressesNoKeys() {
		assertEquals(NOTHING, CouchInput.withPad(NOTHING, 0.2F, -0.2F, false));
	}

	@Test
	void sneakingComesFromTheKeyboardOrTheController() {
		assertEquals(SHIFT_KEY, CouchInput.withPad(NOTHING, 0.0F, 0.0F, true));
		assertEquals(SHIFT_KEY, CouchInput.withPad(SHIFT_KEY, 0.0F, 0.0F, false));
		assertEquals(NOTHING, CouchInput.withPad(NOTHING, 0.0F, 0.0F, false));
	}

	@Test
	void theOtherKeysAreKept() {
		assertEquals(JUMP_AND_SPRINT_KEYS, CouchInput.withPad(JUMP_AND_SPRINT_KEYS, 0.0F, 0.0F, false));
	}
}
