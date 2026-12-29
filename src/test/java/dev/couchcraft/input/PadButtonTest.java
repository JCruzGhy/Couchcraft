package dev.couchcraft.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.lwjgl.sdl.SDLGamepad;

class PadButtonTest {
	@ParameterizedTest
	@EnumSource
	void noTwoButtonsOfAControllerLookTheSame(final PadBrand brand) {
		List<String> symbols = Arrays.stream(PadButton.values()).map(button -> button.symbol(brand)).toList();

		assertEquals(symbols.stream().distinct().toList(), symbols);
	}

	/** Nintendo swaps the letters of Xbox, but the button that confirms is the bottom one on both. */
	@Test
	void theBottomButtonIsNamedAfterItsBrand() {
		assertEquals("A", PadButton.A.symbol(PadBrand.ofType(SDLGamepad.SDL_GAMEPAD_TYPE_XBOXONE)));
		assertEquals("✕", PadButton.A.symbol(PadBrand.ofType(SDLGamepad.SDL_GAMEPAD_TYPE_PS5)));
		assertEquals("B", PadButton.A.symbol(PadBrand.ofType(SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_PRO)));
	}

	@Test
	void anUnknownControllerIsLikeAnXboxOne() {
		assertEquals(PadBrand.XBOX, PadBrand.ofType(SDLGamepad.SDL_GAMEPAD_TYPE_UNKNOWN));
		assertEquals(PadBrand.XBOX, PadBrand.ofType(SDLGamepad.SDL_GAMEPAD_TYPE_STANDARD));
	}
}
