package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import org.junit.jupiter.api.Test;

class ModKeysTest {
	private static KeyMapping key(final String name) {
		return new KeyMapping(name, InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	}

	/** Mods can put theirs in the categories of the game. */
	@Test
	void onlyThoseThatCameLaterAreFromMods() {
		KeyMapping chat = key("couchcraft-test.chat");
		KeyMapping backpack = key("couchcraft-test.backpack");
		ModKeys.setMinecrafts(new KeyMapping[]{chat});
		assertEquals(List.of(backpack), ModKeys.of(new KeyMapping[]{backpack, chat}));
	}
}
