package dev.couchcraft.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.junit.jupiter.api.Test;

/** With the size of the real one, in the views of a 1080p television. */
class FloatingKeyboardTest {
	private static final int WIDTH = 226;
	private static final int HEIGHT = 116;

	private static ScreenRectangle placeFor(final ScreenRectangle box, final int viewWidth, final int viewHeight) {
		return FloatingKeyboard.placeFor(box, WIDTH, HEIGHT, viewWidth, viewHeight);
	}

	@Test
	void inAWideViewItGoesBesideTheMenu() {
		ScreenRectangle place = placeFor(new ScreenRectangle(464, 73, 80, 9), 960, 270);
		assertEquals(960, place.right());
		assertEquals(77, place.top());
	}

	@Test
	void inANarrowViewItGoesBelowTheText() {
		ScreenRectangle place = placeFor(new ScreenRectangle(142, 98, 80, 9), 320, 360);
		assertEquals(360, place.bottom());
		assertEquals(47, place.left());
	}

	@Test
	void itGoesToTheTopIfTheTextIsAtTheBottom() {
		assertEquals(0, placeFor(new ScreenRectangle(4, 340, 300, 12), 320, 360).top());
	}

	@Test
	void itNeverHidesTheTextIfItFitsSomewhereElse() {
		for (int y = 0; y <= 360 - 20; y++) {
			ScreenRectangle box = new ScreenRectangle(100, y, 100, 20);
			assertFalse(placeFor(box, 320, 360).overlaps(box), "with the text at " + y);
		}
	}
}
