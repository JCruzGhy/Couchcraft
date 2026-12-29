package dev.couchcraft.gui;

import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.input.PadAction;
import dev.couchcraft.input.PadBrand;
import dev.couchcraft.input.PadButton;
import dev.couchcraft.render.ButtonSymbol;
import dev.couchcraft.render.ControllerPicture;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** A picture of the controller with what each button does, for whoever plays for the first time. */
public final class ControllerGuideScreen extends Screen {
	private static final int ROW = 13;
	private static final int GAP = 8;
	private static final int TEXT_GAP = 3;
	private static final int LINE = 0xB0FFFFFF;
	private static final int WHITE = 0xFFFFFFFF;

	private final @Nullable Screen parent;
	private final ControllerPicture picture;
	private final List<Label> left = new ArrayList<>();
	private final List<Label> right = new ArrayList<>();

	/** @param spot what it points at in the picture */
	private record Label(String symbol, Component action, ScreenPosition spot) {
	}

	public ControllerGuideScreen(final @Nullable Screen parent, final String player, final ControlSettings controls, final PadBrand brand) {
		super(Component.translatable("couchcraft.controls.title", player));
		this.parent = parent;
		this.picture = ControllerPicture.of(brand);
		for (PadAction action : PadAction.values()) {
			PadButton button = controls.button(action);
			this.add(new Label(button.symbol(brand), action.shortLabel(), this.picture.spot(button)));
		}

		this.add(new Label(PadButton.START.symbol(brand), Component.translatable("couchcraft.guide.pause"), this.picture.spot(PadButton.START)));
		Component walk = Component.translatable("couchcraft.guide.walk");
		Component look = Component.translatable("couchcraft.guide.look");
		this.add(new Label("L", controls.swapSticks ? look : walk, this.picture.leftStick()));
		this.add(new Label("R", controls.swapSticks ? walk : look, this.picture.rightStick()));
		// From top to bottom, so the lines don't cross.
		this.left.sort(Comparator.comparingInt(label -> label.spot.y()));
		this.right.sort(Comparator.comparingInt(label -> label.spot.y()));
	}

	private void add(final Label label) {
		(label.spot.x() < ControllerPicture.WIDTH / 2 ? this.left : this.right).add(label);
	}

	@Override
	protected void init() {
		this.addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(this.width / 2 - 50, this.bottom() + GAP, 100, 20).build()
		);
	}

	private int rows() {
		return Math.max(this.left.size(), this.right.size());
	}

	private int top() {
		return Math.max(ROW + GAP, (this.height - this.rows() * ROW - 20) / 2);
	}

	private int bottom() {
		return this.top() + this.rows() * ROW;
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, this.top() - ROW, WHITE);
		int x = (this.width - ControllerPicture.WIDTH) / 2;
		int y = this.top() + (this.rows() * ROW - ControllerPicture.HEIGHT) / 2;
		this.picture.draw(graphics, x, y);
		this.drawColumn(graphics, this.left, x, y, true);
		this.drawColumn(graphics, this.right, x, y, false);
	}

	/** @param x the corner of the picture */
	private void drawColumn(final GuiGraphicsExtractor graphics, final List<Label> labels, final int x, final int y, final boolean onTheLeft) {
		int rowY = this.top() + (this.rows() - labels.size()) * ROW / 2;
		for (Label label : labels) {
			int symbolWidth = ButtonSymbol.width(this.font, label.symbol);
			int symbolX = onTheLeft ? x - GAP - symbolWidth : x + ControllerPicture.WIDTH + GAP;
			int textX = onTheLeft ? symbolX - TEXT_GAP - this.font.width(label.action) : symbolX + symbolWidth + TEXT_GAP;
			int edge = onTheLeft ? symbolX + symbolWidth : symbolX - 1;
			drawLine(graphics, edge, rowY + ButtonSymbol.HEIGHT / 2, x + label.spot.x(), y + label.spot.y());
			ButtonSymbol.draw(graphics, this.font, label.symbol, symbolX, rowY);
			graphics.text(this.font, label.action, textX, rowY + 2, WHITE, true);
			rowY += ROW;
		}
	}

	private static void drawLine(final GuiGraphicsExtractor graphics, final int fromX, final int fromY, final int toX, final int toY) {
		int steps = Math.max(Math.abs(toX - fromX), Math.abs(toY - fromY));
		for (int step = 0; step <= steps; step++) {
			int x = fromX + Math.round((float)(toX - fromX) * step / steps);
			int y = fromY + Math.round((float)(toY - fromY) * step / steps);
			graphics.fill(x, y, x + 1, y + 1, LINE);
		}

		graphics.fill(toX - 1, toY - 1, toX + 2, toY + 2, WHITE);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
