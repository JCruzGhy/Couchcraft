package dev.couchcraft.gui;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A square button with an item on it, that says what it is when the cursor is on it. */
final class ItemButton extends AbstractButton {
	private static final int ITEM = 16;
	private static final int CHOSEN = 0xFFFFFFFF;

	private final ItemStack icon;
	private final BooleanSupplier chosen;
	private final Runnable action;

	/** @param chosen whether it is the one in use, for tabs */
	ItemButton(final int x, final int y, final int size, final ItemStack icon, final Component name, final BooleanSupplier chosen, final Runnable action) {
		super(x, y, size, size, name);
		this.icon = icon;
		this.chosen = chosen;
		this.action = action;
		this.setTooltip(Tooltip.create(name));
	}

	@Override
	public void onPress(final InputWithModifiers input) {
		this.action.run();
	}

	@Override
	protected void extractContents(final GuiGraphicsExtractor graphics) {
		this.extractDefaultSprite(graphics);
		graphics.item(this.icon, this.getX() + (this.getWidth() - ITEM) / 2, this.getY() + (this.getHeight() - ITEM) / 2);
		if (this.chosen.getAsBoolean()) {
			graphics.fill(this.getX() + 2, this.getBottom() + 1, this.getRight() - 2, this.getBottom() + 3, CHOSEN);
		}
	}

	@Override
	protected void updateWidgetNarration(final NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}
}
