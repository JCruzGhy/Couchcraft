package dev.couchcraft.render;

import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Guests;
import dev.couchcraft.context.PadOwners;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.ButtonHints;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.MenuControls;
import dev.couchcraft.input.PadButton;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

/**
 * Couchcraft's own overlay, drawn last into each player's GUI: what the buttons do, the keys of other mods, the name badge, the
 * join hint and the cursor of whoever is in a menu with a controller.
 */
public final class CouchHud {
	private static final long BADGE_MILLIS = 4000L;
	private static final int INK = 0xFF111111;
	/** Half the width of vanilla's hotbar, which is centered. */
	private static final int HALF_HOTBAR = 91;
	private static final int HINT_MARGIN = 6;
	private static final int BUTTON_ROW = ButtonSymbol.HEIGHT + 1;
	private static final int BUTTONS_LEFT = 4;
	private static final int BUTTONS_TOP = 6;

	/** 11x16 arrow. '#' is outline, '+' is fill. */
	private static final String[] CURSOR = {
		"#          ",
		"##         ",
		"#+#        ",
		"#++#       ",
		"#+++#      ",
		"#++++#     ",
		"#+++++#    ",
		"#++++++#   ",
		"#+++++++#  ",
		"#++++++++# ",
		"#+++++#####",
		"#++#++#    ",
		"#+# #++#   ",
		"##  #++#   ",
		"     #++#  ",
		"     ###   "
	};

	private CouchHud() {
	}

	public static void extract(final GuiGraphicsExtractor graphics) {
		if (!Couch.ready()) {
			return;
		}

		PlayerContext context = Couch.current();
		if (context == null) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		graphics.nextStratum();
		if (Couch.isSplit()) {
			// A permanent hairline in the player's color along the top edge of their view.
			graphics.fill(0, 0, graphics.guiWidth(), 1, context.color().argb());
		}

		if (minecraft.gui.screen() != null || !minecraft.gui.hud.isHidden()) {
			drawButtons(graphics, minecraft, context);
		}

		if (context.controller.wheel().isOpen()) {
			KeyWheelPicture.draw(graphics, minecraft.font, context);
		}

		drawBadge(graphics, minecraft, context);
		if (context.primary && CouchConfig.get().showJoinHint) {
			drawHint(graphics, minecraft, context);
		}

		MenuControls menu = context.controller.menu();
		if (menu.keyboard() != null) {
			menu.keyboard().extract(graphics);
			graphics.nextStratum();
		}

		if (minecraft.gui.screen() != null && menu.isCursorVisible()) {
			int x = (int)menu.cursorGuiX(minecraft.getWindow());
			int y = (int)menu.cursorGuiY(minecraft.getWindow());
			drawCursor(graphics, x, y, context.color().argb());
		}
	}

	/** The title screen has the version and the copyright notice at the very bottom. */
	private static int bottom(final GuiGraphicsExtractor graphics, final Minecraft minecraft) {
		return graphics.guiHeight() - (minecraft.gui.screen() instanceof TitleScreen ? 10 : 0);
	}

	/** What their buttons do right now, in the bottom left corner: below the chat, and beside inventories. At the top while they write there. */
	private static void drawButtons(final GuiGraphicsExtractor graphics, final Minecraft minecraft, final PlayerContext context) {
		List<ButtonHints.Hint> hints = ButtonHints.of(minecraft, context);
		int y = minecraft.gui.screen() instanceof ChatScreen ? BUTTONS_TOP : bottom(graphics, minecraft) - 2 - hints.size() * BUTTON_ROW;
		for (ButtonHints.Hint hint : hints) {
			String symbol = hint.button().symbol(context.pad.brand());
			ButtonSymbol.draw(graphics, minecraft.font, symbol, BUTTONS_LEFT, y);
			graphics.text(minecraft.font, hint.action(), BUTTONS_LEFT + ButtonSymbol.width(minecraft.font, symbol) + 3, y + 2, 0xFFFFFFFF, true);
			y += BUTTON_ROW;
		}
	}

	/** A name badge that fades out a few seconds after joining or picking up a controller. */
	private static void drawBadge(final GuiGraphicsExtractor graphics, final Minecraft minecraft, final PlayerContext context) {
		if (context.isChoosing()) {
			// Still picking a profile: the name isn't theirs yet.
			return;
		}

		long age = System.currentTimeMillis() - context.badgeSince;
		if (age < 0L || age > BADGE_MILLIS || minecraft.gui.screen() != null && minecraft.level != null) {
			return;
		}

		float fade = age < BADGE_MILLIS - 600L ? 1.0F : (BADGE_MILLIS - age) / 600.0F;
		int alpha = Math.round(fade * 255.0F);
		String label = "P" + (context.slot + 1) + "  " + context.name() + (context.pad != null ? "  ·  " + context.pad.name() : "");
		int textWidth = minecraft.font.width(label);
		graphics.fill(4, 5, 4 + textWidth + 10, 5 + 15, ARGB.color(alpha, context.color().argb()));
		graphics.text(minecraft.font, label, 9, 9, ARGB.color(alpha, context.color().ink()), false);
	}

	/** What a controller nobody is using can do. Menus have buttons where it goes, so it waits until P1 closes theirs. */
	private static @Nullable Component hint(final Minecraft minecraft, final PlayerContext primary) {
		Gamepad free = Gamepads.firstUnclaimed();
		boolean loading = PadOwners.isWorldLoading(minecraft);
		Screen screen = minecraft.gui.screen();
		if (free == null || screen != null && !loading && !(screen instanceof TitleScreen)) {
			return null;
		}

		String start = PadButton.START.symbol(free.brand());
		String back = PadButton.BACK.symbol(free.brand());
		if (minecraft.level == null || loading) {
			return hintBeforeTheWorld(primary, loading, start);
		}

		PlayerContext waiting = PadOwners.guestWaitingFor(free);
		if (waiting != null) {
			return Component.translatable("couchcraft.hint.resume", start, waiting.name(), back);
		}

		if (Guests.seatProblem(minecraft) == null) {
			return Component.translatable("couchcraft.hint.join", start, back);
		}

		return primary.pad == null ? Component.translatable("couchcraft.hint.p1", back) : null;
	}

	private static @Nullable Component hintBeforeTheWorld(final PlayerContext primary, final boolean loading, final String start) {
		long waiting = Gamepads.connected().stream().filter(Gamepad::isWaitingToJoin).count();
		if (waiting > 0L) {
			return Component.translatable("couchcraft.hint.waiting", waiting);
		}

		// Until P1 has a controller, the first one to press something is theirs.
		return primary.pad != null || loading ? Component.translatable("couchcraft.hint.join_early", start) : null;
	}

	/** In the bottom right corner, on as many lines as it takes to stay clear of the hotbar. */
	private static void drawHint(final GuiGraphicsExtractor graphics, final Minecraft minecraft, final PlayerContext primary) {
		Component hint = hint(minecraft, primary);
		if (hint == null) {
			return;
		}

		int room = graphics.guiWidth() / 2 - HALF_HOTBAR - 2 * HINT_MARGIN;
		List<FormattedCharSequence> lines = minecraft.font.split(hint, room);
		float pulse = 0.65F + 0.35F * (float)Math.sin(System.currentTimeMillis() / 400.0);
		int color = ARGB.color(Math.round(pulse * 255.0F), 0xFFFFFF);
		int y = bottom(graphics, minecraft) - HINT_MARGIN - lines.size() * minecraft.font.lineHeight;
		for (FormattedCharSequence line : lines) {
			int x = graphics.guiWidth() - HINT_MARGIN - minecraft.font.width(line);
			graphics.text(minecraft.font, line, x, y, color, true);
			y += minecraft.font.lineHeight;
		}
	}

	private static void drawCursor(final GuiGraphicsExtractor graphics, final int x, final int y, final int color) {
		for (int row = 0; row < CURSOR.length; row++) {
			String line = CURSOR[row];
			for (int col = 0; col < line.length(); col++) {
				char c = line.charAt(col);
				if (c == '#') {
					graphics.fill(x + col, y + row, x + col + 1, y + row + 1, INK);
				} else if (c == '+') {
					graphics.fill(x + col, y + row, x + col + 1, y + row + 1, color);
				}
			}
		}
	}
}
