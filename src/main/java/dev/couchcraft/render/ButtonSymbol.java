package dev.couchcraft.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** What is printed on a button, in a little frame, like in the notices of a console. */
public final class ButtonSymbol {
	public static final int HEIGHT = 11;
	private static final int FRAME = 0xFFDDDDDD;
	private static final int INSIDE = 0xFF111111;

	private ButtonSymbol() {
	}

	public static int width(final Font font, final String symbol) {
		return Math.max(HEIGHT + 1, font.width(symbol) + 5);
	}

	public static void draw(final GuiGraphicsExtractor graphics, final Font font, final String symbol, final int x, final int y) {
		int width = width(font, symbol);
		graphics.fill(x, y, x + width, y + HEIGHT, FRAME);
		graphics.fill(x + 1, y + 1, x + width - 1, y + HEIGHT - 1, INSIDE);
		graphics.text(font, symbol, x + (width - font.width(symbol) + 1) / 2, y + 2, 0xFFFFFFFF, false);
	}
}
