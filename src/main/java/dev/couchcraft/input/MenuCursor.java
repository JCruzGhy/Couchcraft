package dev.couchcraft.input;

import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.context.VirtualWindow;
import dev.couchcraft.gui.CursorHint;
import dev.couchcraft.gui.MovingMap;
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
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec2;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLMouse;

/**
 * The cursor a controller moves in the menus. It goes from one thing that can be clicked to the next, and with it if it moves. Only
 * where that isn't enough, in the menus of some mods, a player can let it go free.
 * <p>
 * P1's mouse has a cursor too. The controller doesn't move that one, which may be in another window: it hides it, until the mouse
 * moves.
 */
final class MenuCursor {
	/** How near something a free cursor must stop to go to it, in GUI pixels. Less than from any slot to the edge of its menu. */
	private static final double SNAP_DISTANCE = 6.0;
	/** How far from the last slot is outside an inventory, to drop things. */
	private static final int OUTSIDE = 24;
	/** How much to tilt the stick to go somewhere, and to stop. */
	private static final float TILTED = 0.55F;
	private static final float STRAIGHT = 0.35F;
	/** Lists place their rows when they are drawn, so before that there is no telling what is first. */
	private static final int FRAMES_TO_DRAW = 3;
	private static final int FRAMES_WAITING_FOR_HINT = 20;
	/** The height of a row in vanilla's lists of options. */
	private static final int LIST_ROW = 25;
	private static final int SLIDER_HANDLE = 8;
	/** With the D-pad, from one end of a slider to the other. */
	private static final double SLIDER_STEPS = 20.0;
	/** How much P1 has to move the mouse to take the cursor back, in its own coordinates. */
	private static final double MOUSE_MOVED = 8.0;
	/** The game itself moves the mouse when a menu opens. */
	private static final int FRAMES_IGNORING_MOUSE = 10;

	private final boolean real;
	/** In screen coordinates, from the corner of the player's view. */
	private double x;
	private double y;
	private int framesOpen;
	/** Whether it has had its first place on this screen. */
	private boolean placed;
	private boolean free;
	private boolean stickMoving;
	private @Nullable ScreenDirection stickDirection;
	private final ButtonRepeat stickRepeat = new ButtonRepeat();
	/** Whether the controller has the cursor. Always for a guest; P1's mouse can have it. */
	private boolean byController;
	/** While this moves the cursor itself. */
	private boolean moving;
	/** Where the mouse was when the controller took the cursor. */
	private @Nullable Vec2 mouse;
	/** What it is on, or null if it was left on its own. */
	private MenuTargets.@Nullable Target target;
	/** Where the D-pad is going, while a list scrolls to show it. */
	private @Nullable Jump jump;

	/** From a point in GUI pixels. */
	private record Jump(ScreenDirection direction, int x, int y) {
	}

	MenuCursor(final boolean real) {
		this.real = real;
		this.byController = !real;
	}

	// ---------------------------------------------------------------- every frame

	/** @param usingPad whether this player is on the controller: P1 can also be on the mouse */
	void open(final Minecraft minecraft, final boolean usingPad) {
		this.framesOpen = 0;
		this.placed = !usingPad;
		this.free = false;
		this.stickMoving = false;
		this.stickDirection = null;
		this.stickRepeat.stop();
		this.mouse = null;
		this.target = null;
		this.jump = null;
		if (!this.real) {
			Window window = minecraft.getWindow();
			this.moveTo(minecraft, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
		}
	}

	/** While P1's mouse has it, it is where the mouse is. */
	void followMouse(final Minecraft minecraft) {
		if (!this.byController) {
			MouseHandlerAccessor handler = (MouseHandlerAccessor)minecraft.mouseHandler;
			this.x = handler.couchcraft$xpos() - VirtualWindow.originX();
			this.y = handler.couchcraft$ypos() - VirtualWindow.originY();
		} else if (this.real && SDLMouse.SDL_CursorVisible()) {
			SDLMouse.SDL_HideCursor();
		}
	}

	/** Back in the world, where the mouse is P1's again. */
	void close() {
		if (this.real && this.byController) {
			this.byController = false;
			SDLMouse.SDL_ShowCursor();
		}
	}

	/** P1's mouse has moved, in the coordinates of the window. A nudge isn't enough to take the cursor from the controller. */
	boolean letsMouseMove(final double mouseX, final double mouseY) {
		if (!this.byController || this.moving) {
			return true;
		}

		if (this.mouse == null || this.framesOpen < FRAMES_IGNORING_MOUSE) {
			this.mouse = new Vec2((float)mouseX, (float)mouseY);
			return false;
		}

		if (Math.hypot(mouseX - this.mouse.x, mouseY - this.mouse.y) < MOUSE_MOVED) {
			return false;
		}

		this.close();
		this.target = null;
		this.jump = null;
		return true;
	}

	/** Whether to draw it: the mouse has its own. */
	boolean isByController() {
		return this.byController;
	}

	/** Puts it on something the first time, and goes after what it is on. Not while something is being dragged. */
	void settle(final Minecraft minecraft, final Screen screen, final List<MenuTargets.Target> targets) {
		this.framesOpen++;
		if (!this.placed) {
			Optional<MenuTargets.Target> first = this.first(screen, targets);
			this.placed = first.isPresent();
			first.ifPresent(target -> this.goTo(minecraft, target));
		} else if (this.target != null && !targets.contains(this.target)) {
			this.sameOrNearest(minecraft, screen, targets).ifPresent(target -> this.goTo(minecraft, target));
		}
	}

	private Optional<MenuTargets.Target> first(final Screen screen, final List<MenuTargets.Target> targets) {
		if (this.framesOpen < FRAMES_TO_DRAW) {
			return Optional.empty();
		}

		boolean canHint = screen instanceof CursorHint hint && hint.couchcraft$cursorTarget() != null;
		Optional<MenuTargets.Target> hinted = hinted(screen, targets);
		return hinted.isPresent() || canHint && this.framesOpen < FRAMES_WAITING_FOR_HINT ? hinted : MenuTargets.first(screen, targets);
	}

	/** What the screen says to start on, once it can be clicked. */
	private static Optional<MenuTargets.Target> hinted(final Screen screen, final List<MenuTargets.Target> targets) {
		AbstractWidget wanted = screen instanceof CursorHint hint ? hint.couchcraft$cursorTarget() : null;
		return targets.stream().filter(target -> target.widget() == wanted).findFirst();
	}

	/** What it was on has moved, or is gone, like the things of another tab. */
	private Optional<MenuTargets.Target> sameOrNearest(final Minecraft minecraft, final Screen screen, final List<MenuTargets.Target> targets) {
		Window window = minecraft.getWindow();
		return targets.stream()
			.filter(target -> target.widget() == this.target.widget())
			.findFirst()
			.or(() -> hinted(screen, targets))
			.or(() -> MenuTargets.nearest(targets, this.guiX(window), this.guiY(window), Double.MAX_VALUE));
	}

	// ---------------------------------------------------------------- the stick

	/** Until this menu closes, or again to go back. */
	void toggleFree() {
		this.free = !this.free;
	}

	/** @param dragging whether a button is down, so letting go of the stick must not take what is being dragged anywhere else */
	void moveWithStick(
		final Minecraft minecraft, final Stick stick, final ControlSettings controls, final float seconds, final List<MenuTargets.Target> targets, final boolean dragging
	) {
		if (this.free) {
			this.moveFreely(minecraft, stick, controls, seconds, targets, dragging);
			return;
		}

		ScreenDirection before = this.stickDirection;
		this.stickDirection = directionOf(stick, before == null ? TILTED : STRAIGHT);
		boolean tilted = this.stickDirection != null;
		if (this.stickRepeat.acts(tilted && this.stickDirection != before, tilted, Util.getMillis())) {
			this.step(minecraft, this.stickDirection, dragging);
		}
	}

	/** Over a map it stays in the middle, and what moves is the map. */
	void moveMap(final Minecraft minecraft, final MovingMap map, final Stick stick, final ControlSettings controls, final float seconds, final boolean dragging) {
		if (this.free || map.couchcraft$hasMenuOpen()) {
			// The rows of its menu are all one thing to click, and going to the middle of it would be choosing one.
			this.moveFreely(minecraft, stick, controls, seconds, List.of(), dragging);
			return;
		}

		double distance = controls.cursorSpeed * seconds;
		double right = PadMath.curve(stick.x(), controls.stickDeadzone) * distance;
		double down = PadMath.curve(stick.y(), controls.stickDeadzone) * distance;
		if (!this.placed || right != 0.0 || down != 0.0) {
			this.placed = true;
			this.target = null;
			this.jump = null;
			Window window = minecraft.getWindow();
			this.moveTo(minecraft, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
			map.couchcraft$look(right, down);
		}
	}

	static @Nullable ScreenDirection directionOf(final Stick stick, final float threshold) {
		if (Math.hypot(stick.x(), stick.y()) < threshold) {
			return null;
		}

		if (Math.abs(stick.x()) > Math.abs(stick.y())) {
			return stick.x() > 0.0F ? ScreenDirection.RIGHT : ScreenDirection.LEFT;
		}

		return stick.y() > 0.0F ? ScreenDirection.DOWN : ScreenDirection.UP;
	}

	private void moveFreely(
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

	// ---------------------------------------------------------------- from one thing to the next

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
			next.ifPresentOrElse(target -> this.goTo(minecraft, target), () -> this.goOutside(minecraft, screen, from));
		}
	}

	/** Past the last slot there is nothing to click, but it is where things are dropped. */
	private void goOutside(final Minecraft minecraft, final Screen screen, final Jump from) {
		if (this.target != null && screen instanceof AbstractContainerScreen<?> container && !container.getMenu().getCarried().isEmpty()) {
			boolean sideways = from.direction.getAxis() == ScreenAxis.HORIZONTAL;
			int step = from.direction.isPositive() ? OUTSIDE : -OUTSIDE;
			this.target = null;
			this.moveBy(minecraft, sideways ? step : 0.0, sideways ? 0.0 : step);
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
		this.byController = true;
		this.moving = true;
		minecraft.mouseHandler.onMove(window, windowX, windowY, dx, dy);
		this.moving = false;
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
