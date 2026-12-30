package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.junit.jupiter.api.Test;

class KeyStateTest {
	private final KeyMapping jump = key("couchcraft-test.jump");

	private static KeyMapping key(final String name) {
		return new KeyMapping(name, InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	}

	@Test
	void whatOneHoldsIsNotHeldByTheOther() {
		KeyState ana = new KeyState();
		KeyState luis = new KeyState();
		this.jump.setDown(true);

		ana.saveFromLive();
		luis.loadIntoLive();
		assertFalse(this.jump.isDown());

		luis.saveFromLive();
		ana.loadIntoLive();
		assertTrue(this.jump.isDown());
	}

	/** Some mods do it when they are first used. */
	@Test
	void aKeyThatComesLaterIsSavedToo() {
		KeyState ana = new KeyState();
		ana.saveFromLive();

		KeyMapping backpack = key("couchcraft-test.late-backpack");
		backpack.setDown(true);
		ana.saveFromLive();
		new KeyState().loadIntoLive();
		assertFalse(backpack.isDown());

		ana.loadIntoLive();
		assertTrue(backpack.isDown());
	}
}
