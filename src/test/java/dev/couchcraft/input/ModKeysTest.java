package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.KeyMapping;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModKeysTest {
	private final KeyMapping chat = new KeyMapping("couchcraft-test.chat", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	private final KeyMapping backpack = new KeyMapping("couchcraft-test.backpack", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
	/** As with Fabric API, which says a key for menus isn't down in the world. */
	private final KeyMapping sort = new KeyMapping("couchcraft-test.sort", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC) {
		@Override
		public boolean isDown() {
			return false;
		}
	};

	@BeforeEach
	void theGameHasOnlyTheChat() {
		ModKeys.setMinecrafts(new KeyMapping[]{this.chat});
	}

	/** Mods can put theirs in the categories of the game. */
	@Test
	void onlyThoseThatCameLaterAreFromMods() {
		assertEquals(List.of(this.backpack), ModKeys.of(new KeyMapping[]{this.backpack, this.chat}));
	}

	@Test
	void thoseForMenusAreLeftOut() {
		assertEquals(List.of(this.backpack), ModKeys.of(new KeyMapping[]{this.sort, this.backpack}));
		assertFalse(ModKeys.exist(new KeyMapping[]{this.chat, this.sort}));
		assertTrue(ModKeys.exist(new KeyMapping[]{this.chat, this.backpack}));
	}

	@Test
	void askingDoesNotPressAnything() {
		ModKeys.of(new KeyMapping[]{this.backpack});
		assertFalse(this.backpack.isDown());
	}
}
