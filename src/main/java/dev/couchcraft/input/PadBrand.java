package dev.couchcraft.input;

import org.lwjgl.sdl.SDLGamepad;

/** Whose names a controller has printed on its buttons. Whatever SDL doesn't recognise is laid out like an Xbox one. */
public enum PadBrand {
	XBOX,
	PLAYSTATION,
	NINTENDO;

	static PadBrand ofType(final int sdlType) {
		return switch (sdlType) {
			case SDLGamepad.SDL_GAMEPAD_TYPE_PS3, SDLGamepad.SDL_GAMEPAD_TYPE_PS4, SDLGamepad.SDL_GAMEPAD_TYPE_PS5 -> PLAYSTATION;
			case SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_PRO,
				SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_LEFT,
				SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_RIGHT,
				SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_PAIR -> NINTENDO;
			default -> XBOX;
		};
	}
}
