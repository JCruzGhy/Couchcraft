package dev.couchcraft.gui;

import dev.couchcraft.crafting.Craft;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.CommonComponents;

/** The things that can be made, in rows that scroll. */
final class CraftGrid extends AbstractContainerWidget {
	static final int CELL = 20;
	private static final int ITEM = 16;
	private static final int SLOT = 0xFF8B8B8B;
	private static final int SLOT_SHADOW = 0xFF373737;
	private static final int SLOT_LIGHT = 0xFFFFFFFF;
	private static final int UNDER_CURSOR = 0xFFD8D8D8;
	/** Over what there isn't enough for. */
	private static final int IMPOSSIBLE = 0xA88B8B8B;

	private final int columns;
	private final BiConsumer<Craft, Boolean> onMake;
	private List<Cell> cells = List.of();

	/** @param onMake what to do with the chosen one, and whether to make as many as possible */
	CraftGrid(final int x, final int y, final int columns, final int rows, final BiConsumer<Craft, Boolean> onMake) {
		super(x, y, columns * CELL + SCROLLBAR_WIDTH + 2, rows * CELL, CommonComponents.EMPTY, defaultSettings(CELL));
		this.columns = columns;
		this.onMake = onMake;
	}

	void show(final List<Craft> crafts) {
		this.setFocused(null);
		this.cells = crafts.stream().map(Cell::new).toList();
		this.setScrollAmount(0.0);
	}

	/** Keep the same widget for each surviving result, including when another recipe for it appears. */
	void refresh(final List<Craft> crafts) {
		Map<Craft, Cell> previous = new HashMap<>();
		this.cells.forEach(cell -> previous.put(cell.craft, cell));
		this.cells = crafts.stream().map(craft -> previous.computeIfAbsent(craft, Cell::new)).toList();
		if (this.getFocused() != null && !this.cells.contains(this.getFocused())) {
			this.setFocused(null);
		}

		this.setScrollAmount(this.scrollAmount());
	}

	@Override
	public List<Cell> children() {
		return this.cells;
	}

	@Override
	protected int contentHeight() {
		return Math.ceilDiv(this.cells.size(), this.columns) * CELL;
	}

	@Override
	public void setScrollAmount(final double scrollAmount) {
		super.setScrollAmount(scrollAmount);
		int scrolled = (int)this.scrollAmount();
		for (int i = 0; i < this.cells.size(); i++) {
			this.cells.get(i).setPosition(this.getX() + i % this.columns * CELL, this.getY() + i / this.columns * CELL - scrolled);
		}
	}

	@Override
	protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
		graphics.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());
		for (Cell cell : this.cells) {
			if (cell.getBottom() > this.getY() && cell.getY() < this.getBottom()) {
				cell.extractRenderState(graphics);
			}
		}

		graphics.disableScissor();
		this.extractScrollbar(graphics);
	}

	@Override
	protected void updateWidgetNarration(final NarrationElementOutput output) {
	}

	/** One thing to make. It can be pointed at even if there isn't enough for it, to see what is missing. */
	final class Cell extends AbstractButton {
		private final Craft craft;

		private Cell(final Craft craft) {
			super(0, 0, CELL, CELL, craft.result().getHoverName());
			this.craft = craft;
		}

		Craft craft() {
			return this.craft;
		}

		@Override
		public void onPress(final InputWithModifiers input) {
			CraftGrid.this.onMake.accept(this.craft, input.hasShiftDown());
		}

		@Override
		public void playDownSound(final SoundManager soundManager) {
			if (this.craft.isPossible()) {
				super.playDownSound(soundManager);
			}
		}

		@Override
		protected void extractContents(final GuiGraphicsExtractor graphics) {
			int x = this.getX() + 1;
			int y = this.getY() + 1;
			int size = CELL - 2;
			graphics.fill(x, y, x + size, y + size, SLOT_LIGHT);
			graphics.fill(x, y, x + size - 1, y + size - 1, SLOT_SHADOW);
			graphics.fill(x + 1, y + 1, x + size - 1, y + size - 1, this.isHovered() ? UNDER_CURSOR : SLOT);
			graphics.item(this.craft.result(), x + 1, y + 1);
			graphics.itemDecorations(Minecraft.getInstance().font, this.craft.result(), x + 1, y + 1);
			if (!this.craft.isPossible()) {
				graphics.nextStratum();
				graphics.fill(x + 1, y + 1, x + 1 + ITEM, y + 1 + ITEM, IMPOSSIBLE);
			}
		}

		@Override
		protected void updateWidgetNarration(final NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}
}
