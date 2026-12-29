package dev.couchcraft.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.VirtualWindow;
import dev.couchcraft.gui.ButtonPrompt;
import dev.couchcraft.gui.CursorHint;
import dev.couchcraft.gui.FloatingKeyboard;
import dev.couchcraft.mixin.access.MouseHandlerAccessor;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLMouse;

/**
 * A controller while its player has a screen open: a cursor that does what the mouse does. A guest's cursor is their own; P1's is
 * the real one, which the mouse can move too.
 */
public final class MenuControls {
	/** How near a slot the cursor must stop to go to it, in GUI pixels. Less than from any slot to the edge, to drop things outside. */
	private static final int SNAP_DISTANCE = 14;
	private static final double SCROLL_STEPS_PER_SECOND = 14.0;
	/** How long to wait for a {@link CursorHint} target to get its position: list rows are placed when they are drawn. */
	private static final int HINT_FRAMES = 20;
	private static final long USING_PAD_MILLIS = 600L;
	/** The height of a row in vanilla's lists of options. */
	private static final int LIST_ROW = 25;
	private static final Map<PadButton, ScreenDirection> DPAD = Map.of(
		PadButton.DPAD_UP, ScreenDirection.UP,
		PadButton.DPAD_DOWN, ScreenDirection.DOWN,
		PadButton.DPAD_LEFT, ScreenDirection.LEFT,
		PadButton.DPAD_RIGHT, ScreenDirection.RIGHT
	);

	private final boolean usesRealCursor;
	private @Nullable Screen screen;
	/** The cursor, in screen coordinates from the corner of the player's view. */
	private double cursorX;
	private double cursorY;
	private int hintFramesLeft;
	/** Where the D-pad is going, while a list scrolls to show it. */
	private @Nullable Jump jump;
	private final Map<PadButton, ButtonRepeat> dpadRepeats = new EnumMap<>(PadButton.class);
	private boolean stickMoving;
	private double pendingScroll;
	private @Nullable PadButton heldButton;
	private @Nullable FloatingKeyboard keyboard;
	private boolean speedingUpCredits;

	/** From a point in GUI pixels. */
	private record Jump(ScreenDirection direction, int x, int y) {
	}

	MenuControls(final boolean usesRealCursor) {
		this.usesRealCursor = usesRealCursor;
		DPAD.keySet().forEach(button -> this.dpadRepeats.put(button, new ButtonRepeat()));
	}

	void frame(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final Screen screen, final float seconds) {
		if (this.usesRealCursor) {
			this.followMouse(minecraft);
		}

		if (this.screen != screen) {
			this.open(minecraft, screen);
		}

		if (screen instanceof ButtonPrompt prompt && prompt.isWaitingForButton()) {
			pad.anyPressed().ifPresent(prompt::answer);
			return;
		}

		if (this.keyboard != null) {
			this.updateKeyboard(minecraft, screen);
		}

		if (this.hintFramesLeft > 0 && screen instanceof CursorHint hint) {
			this.goToHint(minecraft, pad, hint);
		}

		if (screen instanceof WinScreen) {
			this.speedUpCredits(screen, pad.held(PadButton.A));
		}

		this.moveWithStick(minecraft, pad, controls, screen, seconds);
		this.moveWithDpad(minecraft, pad, screen);
		this.click(minecraft, pad, PadButton.A, InputConstants.MOUSE_BUTTON_LEFT, 0);
		this.click(minecraft, pad, PadButton.X, InputConstants.MOUSE_BUTTON_LEFT, InputConstants.MOD_SHIFT);
		this.click(minecraft, pad, PadButton.Y, InputConstants.MOUSE_BUTTON_RIGHT, 0);
		this.scroll(minecraft, pad, controls, seconds);
		if (pad.pressed(PadButton.A)) {
			this.openKeyboard(minecraft);
		}

		if (pad.pressed(PadButton.B) && this.keyboard != null) {
			this.closeKeyboard(minecraft);
		} else if (pad.pressed(PadButton.B) || pad.pressed(PadButton.START) && screen instanceof PauseScreen) {
			screen.keyPressed(new KeyEvent(InputConstants.KEY_ESCAPE, SDLKeycode.SDLK_ESCAPE, 0, false));
		}
	}

	/** End a drag even if the old controller will never report another button event. */
	void release(final Minecraft minecraft) {
		if (this.heldButton != null && this.screen != null && this.screen == minecraft.gui.screen()) {
			int button = this.heldButton == PadButton.Y ? InputConstants.MOUSE_BUTTON_RIGHT : InputConstants.MOUSE_BUTTON_LEFT;
			int modifiers = this.heldButton == PadButton.X ? InputConstants.MOD_SHIFT : 0;
			minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(button, modifiers), InputConstants.RELEASE);
		}

		if (this.speedingUpCredits && this.screen != null) {
			this.speedUpCredits(this.screen, false);
		}

		this.heldButton = null;
		this.pendingScroll = 0.0;
		this.close();
	}

	/** Back in the world. */
	void close() {
		this.screen = null;
		this.keyboard = null;
	}

	// ---------------------------------------------------------------- the cursor

	private void open(final Minecraft minecraft, final Screen screen) {
		this.screen = screen;
		this.jump = null;
		this.keyboard = null;
		this.stickMoving = false;
		this.dpadRepeats.values().forEach(ButtonRepeat::stop);
		this.speedingUpCredits = false;
		this.hintFramesLeft = screen instanceof CursorHint ? HINT_FRAMES : 0;
		if (!this.usesRealCursor) {
			Window window = minecraft.getWindow();
			this.cursorX = window.getScreenWidth() / 2.0;
			this.cursorY = window.getScreenHeight() / 2.0;
			minecraft.mouseHandler.onMove(window.handle(), this.cursorX, this.cursorY, 0.0, 0.0);
		}
	}

	private void followMouse(final Minecraft minecraft) {
		MouseHandlerAccessor mouse = (MouseHandlerAccessor)minecraft.mouseHandler;
		this.cursorX = mouse.couchcraft$xpos() - VirtualWindow.originX();
		this.cursorY = mouse.couchcraft$ypos() - VirtualWindow.originY();
	}

	/** P1 can have a controller and be on the keyboard and mouse. */
	boolean isUsing(final Gamepad pad) {
		return !this.usesRealCursor || pad.wasActiveInLast(USING_PAD_MILLIS);
	}

	/** Starts on the widget the screen suggests, unless P1 is using the mouse. */
	private void goToHint(final Minecraft minecraft, final Gamepad pad, final CursorHint hint) {
		this.hintFramesLeft--;
		AbstractWidget target = hint.couchcraft$cursorTarget();
		if (target == null || !this.isUsing(pad)) {
			this.hintFramesLeft = 0;
		} else if (target.getWidth() > 0 && (target.getX() != 0 || target.getY() != 0)) {
			this.hintFramesLeft = 0;
			this.moveToMiddle(minecraft, target.getRectangle());
		}
	}

	private void moveWithStick(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final Screen screen, final float seconds) {
		double distance = controls.cursorSpeed * seconds;
		double dx = PadMath.curve(pad.leftStick().x(), controls.stickDeadzone) * distance;
		double dy = PadMath.curve(pad.leftStick().y(), controls.stickDeadzone) * distance;
		if (dx != 0.0 || dy != 0.0) {
			this.jump = null;
			this.stickMoving = true;
			this.moveBy(minecraft, dx, dy);
		} else if (this.stickMoving) {
			this.stickMoving = false;
			this.stopOnSlot(minecraft, screen);
		}
	}

	/** So that it's enough to get near a slot. Not while dragging, which would leave something in it. */
	private void stopOnSlot(final Minecraft minecraft, final Screen screen) {
		if (screen instanceof AbstractContainerScreen<?> && this.heldButton == null && this.keyboard == null) {
			Window window = minecraft.getWindow();
			MenuTargets.nearest(MenuTargets.visibleIn(screen), (int)this.cursorGuiX(window), (int)this.cursorGuiY(window), SNAP_DISTANCE)
				.ifPresent(place -> this.moveToMiddle(minecraft, place));
		}
	}

	private void moveWithDpad(final Minecraft minecraft, final Gamepad pad, final Screen screen) {
		DPAD.forEach((button, direction) -> {
			if (this.dpadRepeats.get(button).acts(pad.pressed(button), pad.held(button), Util.getMillis())) {
				Window window = minecraft.getWindow();
				this.jump = new Jump(direction, (int)this.cursorGuiX(window), (int)this.cursorGuiY(window));
			}
		});

		if (this.jump != null) {
			Jump next = this.jump;
			this.jump = null;
			this.jump(minecraft, screen, next);
		}
	}

	/** To the next thing to click: a slot, a button, a tab... */
	private void jump(final Minecraft minecraft, final Screen screen, final Jump from) {
		List<ScreenRectangle> targets = this.keyboard != null ? this.keyboard.targets() : MenuTargets.visibleIn(screen);
		Optional<ScreenRectangle> target = MenuTargets.next(targets, from.x, from.y, from.direction);
		if (this.keyboard != null || !this.scrollTowards(screen, from, target)) {
			target.ifPresent(place -> this.moveToMiddle(minecraft, place));
		}
	}

	/** What comes next in a list can be out of sight. Its place is known once the list has been drawn again, so the jump goes on then. */
	private boolean scrollTowards(final Screen screen, final Jump from, final Optional<ScreenRectangle> target) {
		AbstractScrollArea list = MenuTargets.listAt(screen, from.x, from.y).orElse(null);
		boolean sideways = from.direction.getAxis() == ScreenAxis.HORIZONTAL;
		if (list == null || sideways || target.filter(list.getRectangle()::encompasses).isPresent()) {
			return false;
		}

		double before = list.scrollAmount();
		list.setScrollAmount(before + (from.direction.isPositive() ? LIST_ROW : -LIST_ROW));
		int scrolled = (int)(list.scrollAmount() - before);
		if (scrolled == 0) {
			return false;
		}

		this.jump = new Jump(from.direction, from.x, from.y - scrolled);
		return true;
	}

	private void moveBy(final Minecraft minecraft, final double guiX, final double guiY) {
		Window window = minecraft.getWindow();
		double scale = screenPerGuiPixel(window);
		this.moveTo(
			minecraft,
			Math.clamp(this.cursorX + guiX * scale, 0.0, window.getScreenWidth() - 1),
			Math.clamp(this.cursorY + guiY * scale, 0.0, window.getScreenHeight() - 1)
		);
	}

	private void moveToMiddle(final Minecraft minecraft, final ScreenRectangle place) {
		double scale = screenPerGuiPixel(minecraft.getWindow());
		this.moveTo(minecraft, (place.left() + place.width() / 2.0) * scale, (place.top() + place.height() / 2.0) * scale);
	}

	private static double screenPerGuiPixel(final Window window) {
		return (double)window.getScreenWidth() / Math.max(1, window.getGuiScaledWidth());
	}

	private void moveTo(final Minecraft minecraft, final double x, final double y) {
		long window = minecraft.getWindow().handle();
		double dx = x - this.cursorX;
		double dy = y - this.cursorY;
		this.cursorX = x;
		this.cursorY = y;
		if (this.usesRealCursor) {
			// SDL reports the motion, as if the mouse had moved.
			SDLMouse.SDL_WarpMouseInWindow(window, (float)(VirtualWindow.originX() + x), (float)(VirtualWindow.originY() + y));
		} else {
			minecraft.mouseHandler.onMove(window, x, y, dx, dy);
		}
	}

	// ---------------------------------------------------------------- the keyboard on screen

	/** The keys that are on top of this player's screen, if any. */
	public @Nullable FloatingKeyboard keyboard() {
		return this.keyboard;
	}

	/** After clicking on a text box. */
	private void openKeyboard(final Minecraft minecraft) {
		Window window = minecraft.getWindow();
		if (this.keyboard == null && this.screen != null && this.screen == minecraft.gui.screen()) {
			this.keyboard = FloatingKeyboard.forBoxAt(this.screen, (int)this.cursorGuiX(window), (int)this.cursorGuiY(window));
			if (this.keyboard != null) {
				this.keyboard.layOut();
				this.moveToMiddle(minecraft, this.keyboard.middleKey());
			}
		}
	}

	private void updateKeyboard(final Minecraft minecraft, final Screen screen) {
		if (this.keyboard.isUsable(screen)) {
			this.keyboard.layOut();
		} else {
			this.closeKeyboard(minecraft);
		}
	}

	private void closeKeyboard(final Minecraft minecraft) {
		if (this.keyboard.contains(this.cursorGuiX(minecraft.getWindow()), this.cursorGuiY(minecraft.getWindow()))) {
			this.moveToMiddle(minecraft, this.keyboard.box());
		}

		this.keyboard = null;
	}

	/**
	 * A mouse button, also of P1's real mouse, before the screen gets it.
	 *
	 * @return whether it was on the keyboard, so the screen must not get it
	 */
	public boolean clickKeyboard(final MouseButtonEvent event, final boolean pressed) {
		if (this.keyboard == null) {
			return false;
		}

		if (pressed && !this.keyboard.contains(event.x(), event.y())) {
			this.keyboard = null;
			return false;
		}

		if (pressed) {
			this.keyboard.click(event);
		}

		return true;
	}

	// ---------------------------------------------------------------- buttons

	/** The mouse button is down for as long as the pad's, so dragging items works. Only one at a time. */
	private void click(final Minecraft minecraft, final Gamepad pad, final PadButton padButton, final int mouseButton, final int modifiers) {
		if (pad.pressed(padButton) && this.heldButton == null) {
			this.heldButton = padButton;
			minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(mouseButton, modifiers), InputConstants.PRESS);
		} else if (this.heldButton == padButton && !pad.held(padButton)) {
			this.heldButton = null;
			minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(mouseButton, modifiers), InputConstants.RELEASE);
		}
	}

	/** Like holding the space bar. There is nothing to click there. */
	private void speedUpCredits(final Screen credits, final boolean faster) {
		if (faster != this.speedingUpCredits) {
			this.speedingUpCredits = faster;
			KeyEvent space = new KeyEvent(InputConstants.KEY_SPACE, SDLKeycode.SDLK_SPACE, 0, false);
			if (faster) {
				credits.keyPressed(space);
			} else {
				credits.keyReleased(space);
			}
		}
	}

	private void scroll(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final float seconds) {
		this.pendingScroll -= PadMath.curve(pad.rightStick().y(), controls.stickDeadzone) * seconds * SCROLL_STEPS_PER_SECOND;
		while (Math.abs(this.pendingScroll) >= 1.0) {
			double step = Math.signum(this.pendingScroll);
			this.pendingScroll -= step;
			minecraft.mouseHandler.onScroll(minecraft.getWindow().handle(), 0.0, step);
		}
	}

	// ---------------------------------------------------------------- for drawing a guest's cursor

	public boolean isOpen() {
		return this.screen != null;
	}

	/** In GUI pixels. */
	public double cursorGuiX(final Window window) {
		return this.cursorX * window.getGuiScaledWidth() / Math.max(1, window.getScreenWidth());
	}

	public double cursorGuiY(final Window window) {
		return this.cursorY * window.getGuiScaledHeight() / Math.max(1, window.getScreenHeight());
	}
}
