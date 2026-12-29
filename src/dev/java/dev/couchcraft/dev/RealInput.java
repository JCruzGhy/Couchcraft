package dev.couchcraft.dev;

import java.nio.IntBuffer;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLProperties;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.system.JNI;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;
import org.lwjgl.system.windows.INPUT;
import org.lwjgl.system.windows.User32;

/**
 * The keyboard and the mouse of the computer, on Windows. The game can't tell it from someone at the table, but neither can the other
 * programs: it only does something while the game has the focus.
 */
final class RealInput {
	private static final int KEYBOARD = 1;
	private static final int BY_SCAN_CODE = 0x0008;
	private static final int KEY_UP = 0x0002;
	private static final int MOUSE = 0;
	private static final int MOUSE_MOVE = 0x0001;
	private static final int LEFT_BUTTON_DOWN = 0x0002;
	private static final int LEFT_BUTTON_UP = 0x0004;
	private static final int CLICK_BELOW_TOP = 100;
	private static final int CURSOR_INFO_SIZE = 24;
	private static final int CURSOR_SHOWING = 1;

	private static final Set<Key> DOWN = EnumSet.noneOf(Key.class);

	/** By where they are, so the layout of the keyboard doesn't matter. */
	enum Key {
		W(0x11),
		E(0x12),
		LEFT_SHIFT(0x2A),
		SPACE(0x39);

		private final int scanCode;

		Key(final int scanCode) {
			this.scanCode = scanCode;
		}
	}

	private RealInput() {
	}

	static boolean isAvailable() {
		return Platform.get() == Platform.WINDOWS;
	}

	/** Windows doesn't let a program take the focus from another one, so it does what a person would: click on it. */
	static void clickOnGame() {
		long window = Minecraft.getInstance().getWindow().handle();
		SDLVideo.SDL_SetWindowAlwaysOnTop(window, true);
		try (MemoryStack stack = MemoryStack.stackPush()) {
			IntBuffer x = stack.mallocInt(1);
			IntBuffer y = stack.mallocInt(1);
			SDLVideo.SDL_GetWindowPosition(window, x, y);
			User32.SetCursorPos(x.get(0) + Minecraft.getInstance().getWindow().getScreenWidth() / 2, y.get(0) + CLICK_BELOW_TOP);
		}

		send(input -> input.type(MOUSE).DUMMYUNIONNAME_mi(mouse -> mouse.dwFlags(LEFT_BUTTON_DOWN)));
		send(input -> input.type(MOUSE).DUMMYUNIONNAME_mi(mouse -> mouse.dwFlags(LEFT_BUTTON_UP)));
	}

	/** Whether what is typed goes to the game. It can believe so and be wrong. */
	static boolean gameHasFocus() {
		int properties = SDLVideo.SDL_GetWindowProperties(Minecraft.getInstance().getWindow().handle());
		long window = SDLProperties.SDL_GetPointerProperty(properties, SDLVideo.SDL_PROP_WINDOW_WIN32_HWND_POINTER, 0L);
		return window != 0L && JNI.callP(User32.getLibrary().getFunctionAddress("GetForegroundWindow")) == window;
	}

	static void press(final Key key) {
		if (hasFocus("press " + key)) {
			DOWN.add(key);
			send(key, 0);
		}
	}

	static void release(final Key key) {
		if (DOWN.remove(key)) {
			send(key, KEY_UP);
		}
	}

	/** Also when a script was cut short: Windows would go on thinking they are down. */
	static void releaseAll() {
		Set.copyOf(DOWN).forEach(RealInput::release);
	}

	static void moveMouse(final int x, final int y) {
		if (hasFocus("move the mouse")) {
			send(input -> input.type(MOUSE).DUMMYUNIONNAME_mi(mouse -> mouse.dx(x).dy(y).dwFlags(MOUSE_MOVE)));
		}
	}

	/** What Windows shows, whatever the game believes. */
	static boolean isMousePointerVisible() {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			long info = stack.ncalloc(8, 1, CURSOR_INFO_SIZE);
			MemoryUtil.memPutInt(info, CURSOR_INFO_SIZE);
			JNI.callPI(info, User32.getLibrary().getFunctionAddress("GetCursorInfo"));
			boolean showing = (MemoryUtil.memGetInt(info + 4) & CURSOR_SHOWING) != 0;
			boolean hasPicture = MemoryUtil.memGetAddress(info + 8) != 0L;
			return showing && hasPicture;
		}
	}

	private static boolean hasFocus(final String action) {
		boolean focused = gameHasFocus();
		if (!focused) {
			Checks.fail("real-input", "the game lost the focus, so it didn't " + action, null);
		}

		return focused;
	}

	private static void send(final Key key, final int flags) {
		send(input -> input.type(KEYBOARD).DUMMYUNIONNAME_ki(keyboard -> keyboard.wScan((short)key.scanCode).dwFlags(BY_SCAN_CODE | flags)));
	}

	private static void send(final Consumer<INPUT> event) {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			INPUT.Buffer inputs = INPUT.calloc(1, stack);
			event.accept(inputs.get(0));
			User32.SendInput(inputs, INPUT.SIZEOF);
		}
	}
}
