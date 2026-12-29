package dev.couchcraft.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLKeycode;

/**
 * Keys to press with a controller's cursor. What they write reaches the screen as if it had been typed, so it goes to the focused text
 * box, and they never take the focus from it: a real keyboard can be used at the same time.
 */
final class OnScreenKeyboard {
	private static final int COLUMNS = 10;
	private static final int KEY = 20;
	private static final int GAP = 2;
	static final int WIDTH = COLUMNS * (KEY + GAP) - GAP;

	private final Screen screen;
	private final Characters characters;
	private final List<List<Key>> characterRows = new ArrayList<>();
	private final List<Key> bottomRow = new ArrayList<>();
	private int page;
	private boolean upperCase;

	/** What can be written. Every page has rows of the same length, of ten characters at most. */
	enum Characters {
		NAME(List.of("1234567890", "qwertyuiop", "asdfghjkl_", "zxcvbnm")),
		TEXT(
			List.of("1234567890", "qwertyuiop", "asdfghjklñ", "zxcvbnm,./"),
			List.of("áéíóúü¿?¡!", "@#_-+=*~^|", "()[]{}<>:;", "'\"&%$€\\ç·…")
		);

		private final List<List<String>> pages;

		@SafeVarargs
		Characters(final List<String>... pages) {
			this.pages = List.of(pages);
		}
	}

	private static final class Key extends Button.Plain {
		Key(final Component label, final Consumer<Button> action) {
			super(0, 0, KEY, KEY, label, action::accept, DEFAULT_NARRATION);
		}

		@Override
		public boolean shouldTakeFocusAfterInteraction() {
			return false;
		}
	}

	OnScreenKeyboard(final Screen screen, final Characters characters) {
		this.screen = screen;
		this.characters = characters;
		for (String row : characters.pages.getFirst()) {
			this.characterRows.add(row.chars().mapToObj(c -> new Key(Component.empty(), key -> this.type(key.getMessage().getString()))).toList());
		}

		this.addKey(Component.literal("aA"), () -> this.upperCase = !this.upperCase);
		if (characters == Characters.TEXT) {
			this.addKey(Component.literal("?!#"), () -> this.page = (this.page + 1) % characters.pages.size());
			this.addKey(Component.translatable("couchcraft.keyboard.space"), () -> this.type(" "));
		}

		this.addKey(Component.translatable("couchcraft.keyboard.delete"), this::delete);
		this.showCharacters();
	}

	/** Whether that screen already has keys of its own. */
	static boolean isOn(final Screen screen) {
		return screen.children().stream().anyMatch(Key.class::isInstance);
	}

	/** Adds one to the bottom row. */
	OnScreenKeyboard addKey(final Component label, final Runnable action) {
		this.bottomRow.add(new Key(label, key -> {
			action.run();
			this.showCharacters();
		}));
		return this;
	}

	List<AbstractWidget> keys() {
		List<AbstractWidget> keys = new ArrayList<>(this.bottomRow);
		this.characterRows.forEach(keys::addAll);
		return keys;
	}

	/** One in the middle, close to all the others. */
	AbstractWidget middleKey() {
		return this.characterRows.get(2).get(COLUMNS / 2);
	}

	int height() {
		return (this.characterRows.size() + 1) * (KEY + GAP) - GAP;
	}

	void moveTo(final int left, final int top) {
		int y = top;
		for (List<Key> row : this.characterRows) {
			int x = left;
			for (Key key : row) {
				key.setRectangle(KEY, KEY, x, y);
				x += KEY + GAP;
			}

			y += KEY + GAP;
		}

		this.placeBottomRow(left, y);
	}

	/** Across the whole width, with the same room around what each key says, so that all of them can be read whole. */
	private void placeBottomRow(final int left, final int y) {
		Font font = Minecraft.getInstance().font;
		int text = this.bottomRow.stream().mapToInt(key -> font.width(key.getMessage())).sum();
		int room = WIDTH - GAP * (this.bottomRow.size() - 1) - text;
		int x = left;
		for (int i = 0; i < this.bottomRow.size(); i++) {
			Key key = this.bottomRow.get(i);
			int around = room * (i + 1) / this.bottomRow.size() - room * i / this.bottomRow.size();
			key.setRectangle(font.width(key.getMessage()) + around, KEY, x, y);
			x += key.getWidth() + GAP;
		}
	}

	private void showCharacters() {
		List<String> rows = this.characters.pages.get(this.page);
		for (int row = 0; row < rows.size(); row++) {
			String text = this.upperCase ? rows.get(row).toUpperCase(Locale.ROOT) : rows.get(row);
			for (int column = 0; column < text.length(); column++) {
				this.characterRows.get(row).get(column).setMessage(Component.literal(text.substring(column, column + 1)));
			}
		}
	}

	private void type(final String text) {
		text.codePoints().forEach(codepoint -> this.screen.charTyped(new CharacterEvent(codepoint)));
	}

	private void delete() {
		this.screen.keyPressed(new KeyEvent(InputConstants.KEY_BACKSPACE, SDLKeycode.SDLK_BACKSPACE, 0, false));
	}
}
