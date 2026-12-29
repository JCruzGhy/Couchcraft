package dev.couchcraft.input;

import org.lwjgl.sdl.SDLGamepad;

/**
 * A button by its place on the controller, called what an Xbox one calls it. The triggers count as buttons, so controls treat
 * them like any other.
 */
public enum PadButton {
	A(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH, "A", "✕", "B"),
	B(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST, "B", "○", "A"),
	X(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST, "X", "□", "Y"),
	Y(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH, "Y", "△", "X"),
	LB(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER, "LB", "L1", "L"),
	RB(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER, "RB", "R1", "R"),
	LT(PadButton.NOT_AN_SDL_BUTTON, "LT", "L2", "ZL"),
	RT(PadButton.NOT_AN_SDL_BUTTON, "RT", "R2", "ZR"),
	L3(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK, "L3", "L3", "L3"),
	R3(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK, "R3", "R3", "R3"),
	DPAD_UP(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP, "↑", "↑", "↑"),
	DPAD_DOWN(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN, "↓", "↓", "↓"),
	DPAD_LEFT(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT, "←", "←", "←"),
	DPAD_RIGHT(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT, "→", "→", "→"),
	BACK(SDLGamepad.SDL_GAMEPAD_BUTTON_BACK, "BACK", "SHARE", "−"),
	START(SDLGamepad.SDL_GAMEPAD_BUTTON_START, "START", "OPTIONS", "+");

	private static final int NOT_AN_SDL_BUTTON = SDLGamepad.SDL_GAMEPAD_BUTTON_INVALID;

	private final int sdlButton;
	private final String xbox;
	private final String playStation;
	private final String nintendo;

	PadButton(final int sdlButton, final String xbox, final String playStation, final String nintendo) {
		this.sdlButton = sdlButton;
		this.xbox = xbox;
		this.playStation = playStation;
		this.nintendo = nintendo;
	}

	/** Not for the triggers, which SDL reads as axes. */
	public int sdlButton() {
		return this.sdlButton;
	}

	boolean isTrigger() {
		return this.sdlButton == NOT_AN_SDL_BUTTON;
	}

	/** START always pauses, or a player could end up with no way to the menus. */
	public boolean isAssignable() {
		return this != START;
	}

	/** What is printed on it. */
	public String symbol(final PadBrand brand) {
		return switch (brand) {
			case XBOX -> this.xbox;
			case PLAYSTATION -> this.playStation;
			case NINTENDO -> this.nintendo;
		};
	}
}
