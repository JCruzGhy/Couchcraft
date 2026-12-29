package dev.couchcraft.context;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.couchcraft.context.VirtualWindow.Frame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VirtualWindowTest {
	private static final int AUTO = 0;

	@ParameterizedTest(name = "{0}x{1} -> {2}")
	@CsvSource({
		"639, 359, 1", // a quarter of 720p
		"959, 539, 2", // a quarter of 1080p
		"1920, 539, 2", // half of 1080p
		"1920, 1080, 4",
		"300, 200, 1" // too small for any menu
	})
	void autoIsTheLargestScaleMenusFitIn(final int width, final int height, final int scale) {
		assertEquals(scale, Frame.calculateScale(width, height, AUTO, false));
	}

	@Test
	void theOptionLimitsTheScale() {
		assertEquals(2, Frame.calculateScale(1920, 1080, 2, false));
	}

	@ParameterizedTest(name = "{0}x{1}, option {2} -> {3}")
	@CsvSource({
		"1920, 1080, 3, 4", // up, there is room
		"1280, 719, 0, 2", // 3 fits and 4 doesn't
		"639, 359, 0, 1" // 2 would leave 180 of the 222 a large chest needs
	})
	void unicodeNeverMakesMenusTooBig(final int width, final int height, final int option, final int scale) {
		assertEquals(scale, Frame.calculateScale(width, height, option, true));
	}

	@Test
	void aFrameIsMeasuredInItsOwnGuiPixels() {
		// A Retina window: two framebuffer pixels per screen coordinate.
		Frame frame = Frame.of(new Viewport(962, 542, 958, 538), 0.5, 0.5, 2);

		assertEquals(479, frame.guiScaledWidth());
		assertEquals(269, frame.guiScaledHeight());
		assertEquals(481.0, frame.screenX());
		assertEquals(479, frame.screenWidth());
	}
}
