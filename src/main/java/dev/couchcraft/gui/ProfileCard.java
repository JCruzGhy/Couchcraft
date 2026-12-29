package dev.couchcraft.gui;

import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Skins;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** Someone who can play: their face, their name and their color. */
final class ProfileCard extends AbstractButton {
	/** The longest name fits. */
	static final int WIDTH = 108;
	private static final int HEIGHT = 78;
	private static final int FACE = 48;
	private static final int PADDING = 8;
	private static final int WHITE = 0xFFFFFFFF;

	private final Profile profile;
	private final Runnable action;

	ProfileCard(final Profile profile, final Runnable action) {
		super(0, 0, WIDTH, HEIGHT, Component.literal(profile.name()));
		this.profile = profile;
		this.action = action;
	}

	@Override
	public void onPress(final InputWithModifiers input) {
		this.action.run();
	}

	@Override
	protected void extractContents(final GuiGraphicsExtractor graphics) {
		this.extractDefaultSprite(graphics);
		int color = this.profile.color().argb();
		graphics.outline(this.getX(), this.getY(), WIDTH, HEIGHT, this.isHovered() || this.isFocused() ? WHITE : color);
		graphics.outline(this.getX() + 1, this.getY() + 1, WIDTH - 2, HEIGHT - 2, color);
		PlayerFaceExtractor.extractRenderState(graphics, Skins.shown(this.profile), this.getX() + (WIDTH - FACE) / 2, this.getY() + PADDING, FACE);
		graphics.centeredText(
			Minecraft.getInstance().font, this.getMessage(), this.getX() + WIDTH / 2, this.getY() + PADDING + FACE + PADDING / 2 + 1, WHITE
		);
	}

	@Override
	protected void updateWidgetNarration(final NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}
}
