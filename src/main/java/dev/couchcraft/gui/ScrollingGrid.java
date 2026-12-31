package dev.couchcraft.gui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;

/** Things to choose from, all of the same size, in rows that scroll. */
class ScrollingGrid<T extends AbstractWidget> extends AbstractContainerWidget {
	/** Next to the scroll bar. */
	private static final int GAP = 2;

	private final int columns;
	private final int cellWidth;
	private final int cellHeight;
	private List<T> cells = List.of();

	ScrollingGrid(final int x, final int y, final int columns, final int rows, final int cellWidth, final int cellHeight) {
		super(x, y, columns * cellWidth + widthOfScrollbar(), rows * cellHeight, CommonComponents.EMPTY, defaultSettings(cellHeight));
		this.columns = columns;
		this.cellWidth = cellWidth;
		this.cellHeight = cellHeight;
	}

	static int widthOfScrollbar() {
		return SCROLLBAR_WIDTH + GAP;
	}

	/** Others, from the first one. */
	final void show(final List<T> cells) {
		this.setFocused(null);
		this.cells = cells;
		this.setScrollAmount(0.0);
	}

	/** Others that are almost the same, without moving. */
	final void replace(final List<T> cells) {
		this.cells = cells;
		if (this.getFocused() != null && !this.cells.contains(this.getFocused())) {
			this.setFocused(null);
		}

		this.setScrollAmount(this.scrollAmount());
	}

	@Override
	public List<T> children() {
		return this.cells;
	}

	@Override
	protected int contentHeight() {
		return Math.ceilDiv(this.cells.size(), this.columns) * this.cellHeight;
	}

	@Override
	public void setScrollAmount(final double scrollAmount) {
		super.setScrollAmount(scrollAmount);
		int scrolled = (int)this.scrollAmount();
		for (int i = 0; i < this.cells.size(); i++) {
			this.cells.get(i).setPosition(this.getX() + i % this.columns * this.cellWidth, this.getY() + i / this.columns * this.cellHeight - scrolled);
		}
	}

	@Override
	protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
		graphics.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());
		for (T cell : this.cells) {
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
}
