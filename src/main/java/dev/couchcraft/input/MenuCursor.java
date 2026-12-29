package dev.couchcraft.input;

import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.VirtualWindow;
import dev.couchcraft.gui.CursorHint;
import dev.couchcraft.mixin.access.AbstractSliderButtonAccessor;
import dev.couchcraft.mixin.access.MouseHandlerAccessor;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLMouse;

/**
 * The cursor a controller moves in the menus. It is always on something that can be clicked, and goes with it if it moves, unless the
 * stick has left it somewhere else on purpose. A guest's cursor is their own; P1's is the real one, which the mouse can move too.
 */
final class MenuCursor {
	/** How near something the stick must stop to go to it, in GUI pixels. Less than from any slot to the edge, to drop things outside. */
	private static final double SNAP_DISTANCE = 6.0;
	/** Lists place their rows when they are drawn, so before that there is no telling what is first. */
	private static final int FRAMES_TO_DRAW = 3;
	private static final int FRAMES_WAITING_FOR_HINT = 20;
	/** The height of a row in vanilla's lists of options. */
	private static final int LIST_ROW = 25;
	private static final int SLIDER_HANDLE = 8;
	/** With the D-pad, from one end of a slider to the other. */
	private static final double SLIDER_STEPS = 20.0;
	/** What rounding can move the real cursor, in its own coordinates. */
	private static final double STILL = 2.0;

	private final boolean real;
	/** In screen coordinates, from the corner of the player's view. */
	private double x;
	private double y;
	private int framesOpen;
	/** Whether it has had its first place on this screen. */
	private boolean placed;
	private boolean stickMoving;
	/** What it is on, or null if the stick or the mouse left it on its own. */
	private MenuTargets.@Nullable Target target;
	/** Where the D-pad is going, while a list scrolls to show it. */
	private @Nullable Jump jump;

	/** From a point in GUI pixels. */
	private record Jump(ScreenDirection direction, int x, int y) {
	}

	MenuCursor(final boolean real) {
		this.real = real;
	}

	// ---------------------------------------------------------------- every frame

	/** @param usingPad whether this player is on the controller: P1 can also be on the mouse */
	void open(final Minecraft minecraft, final boolean usingPad) {
		this.framesOpen = 0;
		this.placed = !usingPad;
		this.stickMoving = false;
		this.target = null;
		this.jump = null;
		if (!this.real) {
			Window window = minecraft.getWindow();
			this.moveTo(minecraft, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
		}
	}

	/** P1's mouse can have moved it since the last frame. */
	void followMouse(final Minecraft minecraft) {
		if (this.real) {
			MouseHandlerAccessor mouse = (MouseHandlerAccessor)minecraft.mouseHandler;
			double mouseX = mouse.couchcraft$xpos() - VirtualWindow.originX();
			double mouseY = mouse.couchcraft$ypos() - VirtualWindow.originY();
			if (Math.hypot(mouseX - this.x, mouseY - this.y) > STILL) {
				this.target = null;
			}

			this.x = mouseX;
			this.y = mouseY;
		}
	}

	/** Puts it on something the first time, and goes after what it is on. Not while something is being dragged. */
	void settle(final Minecraft minecraft, final Screen screen, final List<MenuTargets.Target> targets) {
		this.framesOpen++;
		if (!this.placed) {
			Optional<MenuTargets.Target> first = this.first(screen, targets);
			this.placed = first.isPresent();
			first.ifPresent(target -> this.goTo(minecraft, target));
		} else if (this.target != null && !targets.contains(this.target)) {
			this.sameOrNearest(minecraft, targets).ifPresent(target -> this.goTo(minecraft, target));
		}
	}

	private Optional<MenuTargets.Target> first(final Screen screen, final List<MenuTargets.Target> targets) {
		if (this.framesOpen < FRAMES_TO_DRAW) {
			return Optional.empty();
		}

		if (screen instanceof CursorHint hint && hint.couchcraft$cursorTarget() instanceof AbstractWidget wanted) {
			Optional<MenuTargets.Target> hinted = targets.stream().filter(target -> target.widget() == wanted).findFirst();
			if (hinted.isPresent() || this.framesOpen < FRAMES_WAITING_FOR_HINT) {
				return hinted;
			}
		}

		return MenuTargets.first(screen, targets);
	}

	/** What it was on has moved, or is gone. */
	private Optional<MenuTargets.Target> sameOrNearest(final Minecraft minecraft, final List<MenuTargets.Target> targets) {
		Window window = minecraft.getWindow();
		return targets.stream()
			.filter(target -> target.widget() == this.target.widget())
			.findFirst()
			.or(() -> MenuTargets.nearest(targets, this.guiX(window), this.guiY(window), Double.MAX_VALUE));
	}

	// ---------------------------------------------------------------- the stick

	/** @param dragging whether a button is down, so letting go of the stick must not take what is being dragged anywhere else */
	void moveWithStick(
		final Minecraft minecraft, final Stick stick, final ControlSettings controls, final float seconds, final List<MenuTargets.Target> targets, final boolean dragging
	) {
		double distance = controls.cursorSpeed * seconds;
		double dx = PadMath.curve(stick.x(), controls.stickDeadzone) * distance;
		double dy = PadMath.curve(stick.y(), controls.stickDeadzone) * distance;
		if (dx != 0.0 || dy != 0.0) {
			this.placed = true;
			this.stickMoving = true;
			this.target = null;
			this.jump = null;
			this.moveBy(minecraft, dx, dy);
		} else if (this.stickMoving) {
			this.stickMoving = false;
			if (!dragging) {
				Window window = minecraft.getWindow();
				MenuTargets.nearest(targets, this.guiX(window), this.guiY(window), SNAP_DISTANCE).ifPresent(target -> this.goTo(minecraft, target));
			}
		}
	}

	// ---------------------------------------------------------------- the D-pad

	/** To the next thing to click: a slot, a button, a tab... */
	void step(final Minecraft minecraft, final ScreenDirection direction, final boolean dragging) {
		if (dragging && this.target != null && this.target.widget() instanceof AbstractSliderButton slider && direction.getAxis() == ScreenAxis.HORIZONTAL) {
			double step = (slider.getWidth() - SLIDER_HANDLE) / SLIDER_STEPS;
			this.moveBy(minecraft, direction.isPositive() ? step : -step, 0.0);
			return;
		}

		Window window = minecraft.getWindow();
		this.placed = true;
		this.jump = new Jump(direction, (int)this.guiX(window), (int)this.guiY(window));
	}

	/** @param canScroll whether what is out of sight can be reached */
	void jump(final Minecraft minecraft, final Screen screen, final List<MenuTargets.Target> targets, final boolean canScroll) {
		if (this.jump == null) {
			return;
		}

		Jump from = this.jump;
		this.jump = null;
		Optional<MenuTargets.Target> next = MenuTargets.next(targets, from.x, from.y, from.direction);
		if (!canScroll || !this.scrollTowards(screen, from, next)) {
			next.ifPresent(target -> this.goTo(minecraft, target));
		}
	}

	/** What comes next in a list can be out of sight. Its place is known once the list has been drawn again, so the jump goes on then. */
	private boolean scrollTowards(final Screen screen, final Jump from, final Optional<MenuTargets.Target> target) {
		AbstractScrollArea list = MenuTargets.listAt(screen, from.x, from.y).orElse(null);
		boolean sideways = from.direction.getAxis() == ScreenAxis.HORIZONTAL;
		if (list == null || sideways || target.map(MenuTargets.Target::place).filter(list.getRectangle()::encompasses).isPresent()) {
			return false;
		}

		double before = list.scrollAmount();
		list.setScrollAmount(before + (from.direction.isPositive() ? LIST_ROW : -LIST_ROW));
		int scrolled = (int)(list.scrollAmount() - before);
		if (scrolled == 0) {
			return false;
		}

		this.target = null;
		this.jump = new Jump(from.direction, from.x, from.y - scrolled);
		return true;
	}

	// ---------------------------------------------------------------- moving it

	void goTo(final Minecraft minecraft, final MenuTargets.Target target) {
		this.placed = true;
		this.target = target;
		ScreenRectangle place = target.place();
		double middle = place.left() + place.width() / 2.0;
		if (target.widget() instanceof AbstractSliderButton slider) {
			// Clicking a slider moves it to the cursor.
			double value = ((AbstractSliderButtonAccessor)slider).couchcraft$value();
			middle = place.left() + SLIDER_HANDLE / 2.0 + value * (place.width() - SLIDER_HANDLE);
		}

		double scale = screenPerGuiPixel(minecraft.getWindow());
		this.moveTo(minecraft, middle * scale, (place.top() + place.height() / 2.0) * scale);
	}

	private void moveBy(final Minecraft minecraft, final double guiX, final double guiY) {
		Window window = minecraft.getWindow();
		double scale = screenPerGuiPixel(window);
		this.moveTo(
			minecraft,
			Math.clamp(this.x + guiX * scale, 0.0, window.getScreenWidth() - 1),
			Math.clamp(this.y + guiY * scale, 0.0, window.getScreenHeight() - 1)
		);
	}

	private void moveTo(final Minecraft minecraft, final double x, final double y) {
		long window = minecraft.getWindow().handle();
		double dx = x - this.x;
		double dy = y - this.y;
		this.x = x;
		this.y = y;
		double windowX = this.real ? VirtualWindow.originX() + x : x;
		double windowY = this.real ? VirtualWindow.originY() + y : y;
		if (this.real) {
			// SDL also reports it later as a movement of the mouse, but not if another window has the focus.
			SDLMouse.SDL_WarpMouseInWindow(window, (float)windowX, (float)windowY);
		}

		minecraft.mouseHandler.onMove(window, windowX, windowY, dx, dy);
	}

	private static double screenPerGuiPixel(final Window window) {
		return (double)window.getScreenWidth() / Math.max(1, window.getGuiScaledWidth());
	}

	/** A button, a tab... anything but the slots, which can be empty. */
	boolean isOnButton() {
		return this.target != null && !(this.target.widget() instanceof SlotWidget);
	}

	/** In GUI pixels. */
	double guiX(final Window window) {
		return this.x / screenPerGuiPixel(window);
	}

	double guiY(final Window window) {
		return this.y * window.getGuiScaledHeight() / Math.max(1, window.getScreenHeight());
	}
}
