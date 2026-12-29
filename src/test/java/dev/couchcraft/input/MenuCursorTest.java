package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minecraft.client.gui.navigation.ScreenDirection;
import org.junit.jupiter.api.Test;

class MenuCursorTest {
	private static final float HALF = 0.5F;

	@Test
	void theStickGoesWhereItIsTiltedMost() {
		assertEquals(ScreenDirection.RIGHT, MenuCursor.directionOf(new Stick(0.9F, 0.3F), HALF));
		assertEquals(ScreenDirection.LEFT, MenuCursor.directionOf(new Stick(-0.9F, -0.3F), HALF));
		assertEquals(ScreenDirection.DOWN, MenuCursor.directionOf(new Stick(0.3F, 0.9F), HALF));
		assertEquals(ScreenDirection.UP, MenuCursor.directionOf(new Stick(-0.3F, -0.9F), HALF));
	}

	@Test
	void aTouchOfTheStickGoesNowhere() {
		assertNull(MenuCursor.directionOf(new Stick(0.3F, 0.3F), HALF));
		assertNull(MenuCursor.directionOf(Stick.CENTERED, HALF));
	}
}
