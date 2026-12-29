package dev.couchcraft.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.lwjgl.sdl.SDLKeycode;

/**
 * Keys on top of any screen, also those of other mods, for whoever clicks one of its text boxes with a controller. It isn't part of
 * the screen, so the screen doesn't have to make room for it or even know about it.
 */
public final class FloatingKeyboard {
	private static final int PADDING = 4;
	private static final int BACKGROUND = 0xE0101010;
	private static final int BORDER = 0xFF555555;
	/** Half of what menus use in the middle of a view, counting an inventory with its recipe book open. */
	private static final int HALF_MENU = 170;

	private final Screen screen;
	private final AbstractWidget box;
	private final OnScreenKeyboard keyboard;
	private ScreenRectangle place = ScreenRectangle.empty();
	private boolean closed;

	private FloatingKeyboard(final Screen screen, final AbstractWidget box) {
		this.screen = screen;
		this.box = box;
		this.keyboard = new OnScreenKeyboard(screen, OnScreenKeyboard.Characters.TEXT);
		if (box instanceof MultiLineEditBox) {
			this.keyboard.addKey(Component.translatable("couchcraft.keyboard.next_line"), this::nextLine);
		}

		this.keyboard.addKey(CommonComponents.GUI_DONE, () -> this.closed = true);
	}

	/** For the text box that point is on, if it can be written in. Null too on the screens that already have keys. */
	public static @Nullable FloatingKeyboard forBoxAt(final Screen screen, final int x, final int y) {
		AbstractWidget box = focusedBox(screen);
		return box != null && box.getRectangle().containsPoint(x, y) && !OnScreenKeyboard.isOn(screen) ? new FloatingKeyboard(screen, box) : null;
	}

	private static @Nullable AbstractWidget focusedBox(final Screen screen) {
		ComponentPath path = screen.getCurrentFocusPath();
		return path != null && path.leafComponent() instanceof AbstractWidget widget && widget.capturesInput() ? widget : null;
	}

	private void nextLine() {
		this.screen.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, SDLKeycode.SDLK_RETURN, 0, false));
	}

	/** Whether there is still something to write in. */
	public boolean isUsable(final @Nullable Screen current) {
		return !this.closed && current == this.screen && focusedBox(this.screen) == this.box;
	}

	/** Every frame: the view can change size. */
	public void layOut() {
		int width = OnScreenKeyboard.WIDTH + 2 * PADDING;
		int height = this.keyboard.height() + 2 * PADDING;
		this.place = placeFor(this.box.getRectangle(), width, height, this.screen.width, this.screen.height);
		this.keyboard.moveTo(this.place.left() + PADDING, this.place.top() + PADDING);
	}

	/** Beside the menu if it fits there, and if not, at the bottom or at the top, wherever it doesn't hide the text. */
	static ScreenRectangle placeFor(final ScreenRectangle box, final int width, final int height, final int viewWidth, final int viewHeight) {
		int bottom = viewHeight - height;
		if (viewWidth / 2 + HALF_MENU + width <= viewWidth) {
			return new ScreenRectangle(viewWidth - width, bottom / 2, width, height);
		}

		return new ScreenRectangle((viewWidth - width) / 2, box.bottom() <= bottom || box.top() < height ? bottom : 0, width, height);
	}

	public boolean contains(final double x, final double y) {
		return this.place.containsPoint((int)x, (int)y);
	}

	/** A press on the keyboard. What is under it doesn't notice. */
	public void click(final MouseButtonEvent event) {
		for (AbstractWidget key : this.keyboard.keys()) {
			if (key.mouseClicked(event, false)) {
				return;
			}
		}
	}

	/** The place of every key, for the D-pad. */
	public List<ScreenRectangle> targets() {
		return this.keyboard.keys().stream().map(AbstractWidget::getRectangle).toList();
	}

	public ScreenRectangle middleKey() {
		return this.keyboard.middleKey().getRectangle();
	}

	public ScreenRectangle box() {
		return this.box.getRectangle();
	}

	public void extract(final GuiGraphicsExtractor graphics) {
		graphics.nextStratum();
		graphics.fill(this.place.left(), this.place.top(), this.place.right(), this.place.bottom(), BORDER);
		graphics.fill(this.place.left() + 1, this.place.top() + 1, this.place.right() - 1, this.place.bottom() - 1, BACKGROUND);
		this.keyboard.keys().forEach(key -> key.extractRenderState(graphics));
	}
}
