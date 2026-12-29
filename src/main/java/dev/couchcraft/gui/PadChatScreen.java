package dev.couchcraft.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLKeycode;

/** The chat, with keys for whoever has no keyboard. They go at the top: commands are suggested just above the text. */
public final class PadChatScreen extends ChatScreen implements CursorHint {
	private static final int TOP = 6;

	private final OnScreenKeyboard keyboard = new OnScreenKeyboard(this, OnScreenKeyboard.Characters.TEXT)
		.addKey(Component.translatable("couchcraft.keyboard.complete"), this::complete)
		.addKey(Component.translatable("couchcraft.keyboard.send"), this::send);

	public PadChatScreen(final String initial, final boolean isDraft) {
		super(initial, isDraft);
	}

	@Override
	protected void init() {
		super.init();
		this.keyboard.moveTo((this.width - OnScreenKeyboard.WIDTH) / 2, TOP);
		this.keyboard.keys().forEach(this::addRenderableWidget);
	}

	/** Writes the first suggestion, and then each of the others: they are drawn, but a cursor has nothing to go to. */
	private void complete() {
		this.keyPressed(new KeyEvent(InputConstants.KEY_TAB, SDLKeycode.SDLK_TAB, 0, false));
	}

	private void send() {
		this.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, SDLKeycode.SDLK_RETURN, 0, false));
	}

	@Override
	public AbstractWidget couchcraft$cursorTarget() {
		return this.keyboard.middleKey();
	}
}
