package dev.couchcraft.render;

import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.KeyWheel;
import dev.couchcraft.input.PadAction;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** Draws the {@link KeyWheel} of a player: their keys around the middle, and there the chosen one or whose they are. */
final class KeyWheelPicture {
	/** Wider than high, as names are. It fits in the smallest view, between the player list and the hearts. */
	private static final int RADIUS_X = 95;
	private static final int RADIUS_Y = 56;
	private static final int BELOW_THE_MIDDLE = 6;
	/** The title and the pages, from the middle: the crosshair stays between them. */
	private static final int TITLE_TOP = -29;
	private static final int PAGES_TOP = 5;
	private static final int PADDING = 4;
	private static final int ROW = 13;
	private static final int MARGIN = 4;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int BACKGROUND = 0xB0101010;
	private static final String CUT = "…";

	private KeyWheelPicture() {
	}

	static void draw(final GuiGraphicsExtractor graphics, final Font font, final PlayerContext player) {
		KeyWheel wheel = player.controller.wheel();
		int x = graphics.guiWidth() / 2;
		int y = graphics.guiHeight() / 2 + BELOW_THE_MIDDLE;
		drawMiddle(graphics, font, player, wheel, x, y);
		List<KeyMapping> keys = wheel.page().keys();
		for (int i = 0; i < keys.size(); i++) {
			double angle = 2.0 * Math.PI * i / keys.size();
			int color = keys.get(i) == wheel.chosen() ? player.color().argb() : BACKGROUND;
			drawKey(graphics, font, nameOf(keys.get(i)), x, y, Math.sin(angle), -Math.cos(angle), color);
		}
	}

	private static String nameOf(final KeyMapping key) {
		return Component.translatable(key.getName()).getString();
	}

	private static void drawMiddle(
		final GuiGraphicsExtractor graphics, final Font font, final PlayerContext player, final KeyWheel wheel, final int x, final int y
	) {
		String title = cut(font, wheel.chosen() == null ? wheel.page().category().label().getString() : nameOf(wheel.chosen()), 2 * (RADIUS_X - MARGIN));
		drawLabel(graphics, font, title, x - labelWidth(font, title) / 2, y + TITLE_TOP, BACKGROUND);
		if (wheel.pageCount() == 1) {
			return;
		}

		String number = wheel.pageNumber() + "/" + wheel.pageCount();
		String previous = player.controls().button(PadAction.PREVIOUS_ITEM).symbol(player.pad.brand());
		String next = player.controls().button(PadAction.NEXT_ITEM).symbol(player.pad.brand());
		int width = labelWidth(font, number);
		drawLabel(graphics, font, number, x - width / 2, y + PAGES_TOP, BACKGROUND);
		ButtonSymbol.draw(graphics, font, previous, x - width / 2 - 1 - ButtonSymbol.width(font, previous), y + PAGES_TOP + 1);
		ButtonSymbol.draw(graphics, font, next, x - width / 2 + width + 1, y + PAGES_TOP + 1);
	}

	/**
	 * Those on the sides grow outwards, away from the middle.
	 *
	 * @param right how far to the right of the middle, from -1 to 1
	 * @param down how far below it, from -1 to 1
	 */
	private static void drawKey(
		final GuiGraphicsExtractor graphics, final Font font, final String name, final int x, final int y, final double right, final double down, final int color
	) {
		int room = graphics.guiWidth() / 2 - RADIUS_X - MARGIN - 2 * PADDING;
		String text = cut(font, name, room);
		int width = labelWidth(font, text);
		int side = (int)Math.signum(Math.round(right * RADIUS_X));
		int left = x + (int)Math.round(right * RADIUS_X) + (side - 1) * width / 2;
		int top = y + (int)Math.round(down * RADIUS_Y) - ROW / 2;
		drawLabel(graphics, font, text, left, top, color);
	}

	private static int labelWidth(final Font font, final String text) {
		return font.width(text) + 2 * PADDING;
	}

	private static void drawLabel(final GuiGraphicsExtractor graphics, final Font font, final String text, final int left, final int top, final int color) {
		graphics.fill(left, top, left + labelWidth(font, text), top + ROW, color);
		graphics.text(font, text, left + PADDING, top + 3, WHITE, true);
	}

	private static String cut(final Font font, final String text, final int width) {
		return font.width(text) <= width ? text : font.plainSubstrByWidth(text, width - font.width(CUT)) + CUT;
	}
}
