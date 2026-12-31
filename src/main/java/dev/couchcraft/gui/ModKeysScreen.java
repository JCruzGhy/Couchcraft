package dev.couchcraft.gui;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.ModKeys;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** What the keys of other mods do, for whoever plays with a controller: the mods on the left, and what can be done with the chosen one on the right. */
public final class ModKeysScreen extends Screen implements CursorHint, Tabbed {
	private static final int ROW = 20;
	private static final int TOP = 24;
	private static final int BOTTOM = 8;
	private static final int GAP = 6;
	/** The names of the mods are short. In a narrow view there is less of both. */
	private static final int MODS_WIDTH = 124;
	private static final int ACTIONS_WIDTH = 204;
	private static final int WHITE = 0xFFFFFFFF;
	/** Which one each player had open. People often want the same mod again. */
	private static final Map<PlayerContext, Integer> LAST = new WeakHashMap<>();

	private final PlayerContext player;
	private final List<ModKeys.Section> sections;
	private int chosen;
	private @Nullable ScrollingGrid<Row> mods;
	private @Nullable ScrollingGrid<Row> actions;

	private ModKeysScreen(final PlayerContext player, final List<ModKeys.Section> sections) {
		super(Component.translatable("couchcraft.mods.title"));
		this.player = player;
		this.sections = sections;
		this.chosen = Math.min(LAST.getOrDefault(player, 0), sections.size() - 1);
	}

	/** For whoever is live. */
	public static void open(final Minecraft minecraft) {
		minecraft.gui.setScreen(new ModKeysScreen(Couch.current(), ModKeys.sections(minecraft.options.keyMappings)));
	}

	@Override
	protected void init() {
		int bars = 2 * ScrollingGrid.widthOfScrollbar();
		int room = Math.min(this.width - 2 * GAP, MODS_WIDTH + ACTIONS_WIDTH + GAP + bars) - GAP - bars;
		int modsWidth = room * MODS_WIDTH / (MODS_WIDTH + ACTIONS_WIDTH);
		int rows = Math.max(1, (this.height - TOP - BOTTOM) / ROW);
		int left = (this.width - room - GAP - bars) / 2;
		this.mods = this.addRenderableWidget(new ScrollingGrid<>(left, TOP, 1, rows, modsWidth, ROW));
		this.actions = this.addRenderableWidget(new ScrollingGrid<>(this.mods.getRight() + GAP, TOP, 1, rows, room - modsWidth, ROW));
		this.mods.show(this.sections.stream().map(section -> this.rowOf(section, modsWidth)).toList());
		this.show(this.chosen);
	}

	private Row rowOf(final ModKeys.Section section, final int width) {
		int index = this.sections.indexOf(section);
		return new Row(width, section.name(), null, () -> index == this.chosen, () -> this.show(index));
	}

	private void show(final int index) {
		this.chosen = index;
		LAST.put(this.player, index);
		int width = this.actions.getWidth() - ScrollingGrid.widthOfScrollbar();
		this.actions.show(this.sections.get(index).actions().stream()
			.map(action -> new Row(width, action.name(), action.key(), () -> false, () -> this.press(action.key())))
			.toList());
		this.scrollToChosen();
	}

	private void scrollToChosen() {
		int top = this.chosen * ROW;
		int visible = this.mods.getHeight();
		this.mods.setScrollAmount(Math.clamp(this.mods.scrollAmount(), Math.max(0, top + ROW - visible), top));
	}

	/** Back in the world, because that is where they work. */
	private void press(final KeyMapping key) {
		this.onClose();
		this.player.controller.tap(key);
	}

	@Override
	public void changeTab(final int step) {
		this.show(Math.floorMod(this.chosen + step, this.sections.size()));
	}

	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.actions == null || this.actions.children().isEmpty() ? null : this.actions.children().getFirst();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, GAP + 2, WHITE);
	}

	/** One of the mods, or one of the things that can be done with it. */
	public static final class Row extends AbstractButton {
		private final @Nullable KeyMapping key;
		private final Runnable action;

		private Row(final int width, final Component name, final @Nullable KeyMapping key, final BooleanSupplier chosen, final Runnable action) {
			super(0, 0, width, ROW, name);
			this.key = key;
			this.action = action;
			this.setOverrideRenderHighlightedSprite(() -> chosen.getAsBoolean() || this.isHovered() || this.isFocused());
		}

		/** What it presses, or null for a mod. */
		public @Nullable KeyMapping key() {
			return this.key;
		}

		@Override
		public void onPress(final InputWithModifiers input) {
			this.action.run();
		}

		@Override
		protected void extractContents(final GuiGraphicsExtractor graphics) {
			this.extractDefaultSprite(graphics);
			this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
		}

		@Override
		protected void updateWidgetNarration(final NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}
}
