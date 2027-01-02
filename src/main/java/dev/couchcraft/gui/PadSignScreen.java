package dev.couchcraft.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.lwjgl.sdl.SDLKeycode;

/**
 * Any kind of sign, with keys for whoever has no keyboard. The sign is at the top instead of in the middle, so that everything fits
 * in a quarter of the window.
 * <p>
 * It is one of vanilla's screens for the mods that ask whether somebody is writing on a sign.
 */
public final class PadSignScreen extends SignEditScreen implements CursorHint {
	private static final int LINE_HEIGHT = 10;
	private static final int TEXT_HEIGHT = 4 * LINE_HEIGHT;
	private static final int TEXT_TOP = 32;
	private static final int KEYBOARD_TOP = TEXT_TOP + TEXT_HEIGHT + 6;
	/** The board, without its post, in the texture of vanilla's sign screen. */
	private static final int BOARD_WIDTH = 24;
	private static final int BOARD_HEIGHT = 12;
	private static final int TEXTURE_HEIGHT = 26;
	private static final float BOARD_SCALE = 3.9F;

	private final Identifier texture = boardOf(this.woodType.name());
	private final OnScreenKeyboard keyboard = new OnScreenKeyboard(this, OnScreenKeyboard.Characters.TEXT)
		.addKey(Component.translatable("couchcraft.keyboard.next_line"), this::nextLine);

	public PadSignScreen(final SignBlockEntity sign, final SignTextSlot slot, final boolean shouldFilter) {
		super(sign, slot, shouldFilter);
	}

	/** The woods of other mods say whose they are, like {@code betterend:dragon_tree}. */
	static Identifier boardOf(final String wood) {
		return Identifier.parse(wood).withPath(name -> "textures/gui/signs/" + name + ".png");
	}

	@Override
	protected void init() {
		super.init();
		this.keyboard.keys().forEach(this::addRenderableWidget);
	}

	@Override
	protected void repositionElements() {
		super.repositionElements();
		this.keyboard.moveTo((this.width - OnScreenKeyboard.WIDTH) / 2, KEYBOARD_TOP);
	}

	private void nextLine() {
		this.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, SDLKeycode.SDLK_RETURN, 0, false));
	}

	/** From the middle of the screen. */
	@Override
	protected int getSignTextYOffset() {
		return TEXT_TOP + TEXT_HEIGHT / 2 - this.height / 2;
	}

	@Override
	protected int getSignTextSpacing() {
		return LINE_HEIGHT;
	}

	@Override
	protected void extractSignBackground(final GuiGraphicsExtractor graphics) {
		graphics.pose().translate(0.0F, this.getSignTextYOffset());
		graphics.pose().scale(BOARD_SCALE, BOARD_SCALE);
		graphics.blit(
			GuiPipeline.TEXTURED, this.texture, -BOARD_WIDTH / 2, -BOARD_HEIGHT / 2, 0.0F, 0.0F, BOARD_WIDTH, BOARD_HEIGHT, BOARD_WIDTH, TEXTURE_HEIGHT
		);
	}

	@Override
	public AbstractWidget couchcraft$cursorTarget() {
		return this.keyboard.middleKey();
	}
}
