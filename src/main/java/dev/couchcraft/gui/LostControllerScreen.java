package dev.couchcraft.gui;

import dev.couchcraft.context.LostControllers;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.input.PadButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Why the game has stopped. {@link LostControllers} opens and closes it. */
public final class LostControllerScreen extends Screen {
	private static final int LINE = 9;
	private static final int MARGIN = 20;

	public LostControllerScreen() {
		super(Component.translatable("couchcraft.lost.title"));
	}

	@Override
	protected void init() {
		LostControllers.waitingFor().ifPresent(this::explain);
	}

	/** The button is well below the middle, where a controller's cursor starts: nobody should press it by accident. */
	private void explain(final PlayerContext player) {
		int width = Math.min(310, this.width - MARGIN);
		int top = this.height / 2 - 5 * LINE;
		StringWidget title = new StringWidget(Component.translatable("couchcraft.lost.whose", player.tag().append(" "), player.name()), this.font);
		title.setPosition((this.width - title.getWidth()) / 2, top);
		this.addRenderableWidget(title);

		Component start = Component.literal(PadButton.START.symbol(player.missingPad().brand()));
		MultiLineTextWidget help = new MultiLineTextWidget(Component.translatable("couchcraft.lost.help", start), this.font)
			.setMaxWidth(width)
			.setCentered(true);
		help.setPosition((this.width - help.getWidth()) / 2, top + 2 * LINE);
		this.addRenderableWidget(help);

		this.addRenderableWidget(
			Button.builder(Component.translatable("couchcraft.lost.go_on"), button -> LostControllers.stopWaiting())
				.bounds(this.width / 2 - 100, this.height / 2 + 4 * LINE, 200, 20)
				.build()
		);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
