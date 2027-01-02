package dev.couchcraft.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.gui.ButtonPrompt;
import dev.couchcraft.gui.FloatingKeyboard;
import dev.couchcraft.gui.FreeCursor;
import dev.couchcraft.gui.MovingMap;
import dev.couchcraft.gui.Tabbed;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLKeycode;

/** A controller while its player has a screen open: it does what a mouse would, with a {@link MenuCursor}. */
public final class MenuControls {
	private static final double SCROLL_STEPS_PER_SECOND = 14.0;
	private static final long USING_PAD_MILLIS = 600L;
	private static final Map<PadButton, ScreenDirection> DPAD = Map.of(
		PadButton.DPAD_UP, ScreenDirection.UP,
		PadButton.DPAD_DOWN, ScreenDirection.DOWN,
		PadButton.DPAD_LEFT, ScreenDirection.LEFT,
		PadButton.DPAD_RIGHT, ScreenDirection.RIGHT
	);

	/** P1's, who has a mouse too. */
	private final boolean primary;
	private final MenuCursor cursor;
	private final Map<PadButton, ButtonRepeat> dpadRepeats = new EnumMap<>(PadButton.class);
	private @Nullable Screen screen;
	private double pendingScroll;
	private @Nullable PadButton heldButton;
	private SlotControls slotControls = SlotControls.DEFAULT;
	private @Nullable FloatingKeyboard keyboard;
	private boolean speedingUpCredits;

	MenuControls(final boolean primary) {
		this.primary = primary;
		this.cursor = new MenuCursor(primary);
		DPAD.keySet().forEach(button -> this.dpadRepeats.put(button, new ButtonRepeat()));
	}

	void frame(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final Screen screen, final float seconds) {
		this.cursor.followMouse(minecraft);
		if (this.screen != screen) {
			this.open(minecraft, pad, screen);
		}

		if (screen instanceof ButtonPrompt prompt && prompt.isWaitingForButton()) {
			pad.anyPressed().ifPresent(prompt::answer);
			return;
		}

		if (screen instanceof WinScreen) {
			this.speedUpCredits(screen, pad.held(PadButton.A));
		}

		this.updateKeyboard(minecraft, screen);
		this.moveCursor(minecraft, pad, controls, screen, seconds);
		this.click(minecraft, pad, PadButton.A);
		this.click(minecraft, pad, PadButton.X);
		this.click(minecraft, pad, PadButton.Y);
		this.scroll(minecraft, pad, controls, seconds);
		if (this.keyboard == null && this.heldButton == null && screen == minecraft.gui.screen() && pad.pressed(PadButton.LB) != pad.pressed(PadButton.RB)) {
			int direction = pad.pressed(PadButton.RB) ? 1 : -1;
			if (screen instanceof Tabbed tabs) {
				tabs.changeTab(direction);
			} else {
				MenuTargets.changeTab(screen, direction);
			}
		}

		if (pad.pressed(PadButton.A)) {
			this.openKeyboard(minecraft);
		}

		if (pad.pressed(PadButton.B) && this.keyboard != null) {
			this.closeKeyboard(minecraft);
		} else if (pad.pressed(PadButton.B) || pad.pressed(PadButton.START) && screen instanceof PauseScreen) {
			screen.keyPressed(new KeyEvent(InputConstants.KEY_ESCAPE, SDLKeycode.SDLK_ESCAPE, 0, false));
		}
	}

	private void open(final Minecraft minecraft, final Gamepad pad, final Screen screen) {
		this.screen = screen;
		this.keyboard = null;
		this.speedingUpCredits = false;
		this.dpadRepeats.values().forEach(ButtonRepeat::stop);
		this.cursor.open(minecraft, this.isUsing(pad));
		if (screen instanceof FreeCursor) {
			this.cursor.toggleFree();
		}
	}

	/** End a drag even if the old controller will never report another button event. */
	void release(final Minecraft minecraft) {
		if (this.heldButton != null && this.screen != null && this.screen == minecraft.gui.screen()) {
			this.sendClick(minecraft, this.heldButton, InputConstants.RELEASE);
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
		this.cursor.close();
	}

	/** P1 can have a controller and be on the keyboard and mouse. */
	boolean isUsing(final Gamepad pad) {
		return !this.primary || pad.wasActiveInLast(USING_PAD_MILLIS);
	}

	// ---------------------------------------------------------------- the cursor

	private void moveCursor(final Minecraft minecraft, final Gamepad pad, final ControlSettings controls, final Screen screen, final float seconds) {
		List<MenuTargets.Target> targets = this.keyboard != null
			? this.keyboard.keys().stream().map(MenuTargets.Target::of).toList()
			: MenuTargets.visibleIn(screen);
		boolean dragging = this.heldButton != null;
		if (!dragging) {
			this.cursor.settle(minecraft, screen, targets);
		}

		if (pad.pressed(PadButton.L3)) {
			this.cursor.toggleFree();
		}

		if (screen instanceof MovingMap map && this.keyboard == null) {
			this.cursor.moveMap(minecraft, map, pad.leftStick(), controls, seconds, dragging);
		} else {
			this.cursor.moveWithStick(minecraft, pad.leftStick(), controls, seconds, targets, dragging);
		}

		DPAD.forEach((button, direction) -> {
			if (this.dpadRepeats.get(button).acts(pad.pressed(button), pad.held(button), Util.getMillis())) {
				this.cursor.step(minecraft, direction, dragging);
			}
		});
		this.cursor.jump(minecraft, screen, targets, this.keyboard == null);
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
				this.cursor.goTo(minecraft, MenuTargets.Target.of(this.keyboard.middleKey()));
			}
		}
	}

	private void updateKeyboard(final Minecraft minecraft, final Screen screen) {
		if (this.keyboard == null) {
			return;
		}

		if (this.keyboard.isUsable(screen)) {
			this.keyboard.layOut();
		} else {
			this.closeKeyboard(minecraft);
		}
	}

	private void closeKeyboard(final Minecraft minecraft) {
		this.cursor.goTo(minecraft, MenuTargets.Target.of(this.keyboard.box()));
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
	private void click(final Minecraft minecraft, final Gamepad pad, final PadButton padButton) {
		if (pad.pressed(padButton) && this.heldButton == null) {
			this.slotControls = SlotControls.at(this.screen);
			if (this.slotControls == SlotControls.CATALOGUE && padButton == PadButton.Y && minecraft.player != null) {
				SlotControls.copyToHotbar(this.screen, minecraft.player.getInventory());
				return;
			}

			this.heldButton = padButton;
			this.sendClick(minecraft, padButton, InputConstants.PRESS);
		} else if (this.heldButton == padButton && !pad.held(padButton)) {
			this.heldButton = null;
			this.sendClick(minecraft, padButton, InputConstants.RELEASE);
		}
	}

	private void sendClick(final Minecraft minecraft, final PadButton button, final int action) {
		int mouseButton = button == this.slotControls.split ? InputConstants.MOUSE_BUTTON_RIGHT : InputConstants.MOUSE_BUTTON_LEFT;
		int modifiers = button == this.slotControls.move ? InputConstants.MOD_SHIFT : 0;
		minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), new MouseButtonInfo(mouseButton, modifiers), action);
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

	boolean isOnButton() {
		return this.cursor.isOnButton();
	}

	/** Whether P1's mouse may move, or the controller has the cursor. */
	public boolean letsMouseMove(final double mouseX, final double mouseY) {
		return this.cursor.letsMouseMove(mouseX, mouseY);
	}

	// ---------------------------------------------------------------- for drawing the cursor

	public boolean isCursorVisible() {
		return this.screen != null && this.cursor.isByController();
	}

	/** In GUI pixels. */
	public double cursorGuiX(final Window window) {
		return this.cursor.guiX(window);
	}

	public double cursorGuiY(final Window window) {
		return this.cursor.guiY(window);
	}
}
