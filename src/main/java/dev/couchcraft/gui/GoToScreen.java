package dev.couchcraft.gui;

import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.Reunion;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Who to go to, when there is more than one. */
public final class GoToScreen extends Screen {
	private static final int WIDTH = 204;
	private static final int ROW = 24;

	private final Screen parent;
	private final PlayerContext player;

	public GoToScreen(final Screen parent, final PlayerContext player) {
		super(Component.translatable("couchcraft.goto.title"));
		this.parent = parent;
		this.player = player;
	}

	@Override
	protected void init() {
		List<PlayerContext> destinations = Reunion.destinations(this.player);
		int left = (this.width - WIDTH) / 2;
		int y = (this.height - (destinations.size() + 2) * ROW) / 2;
		StringWidget title = new StringWidget(this.title, this.font);
		title.setPosition((this.width - title.getWidth()) / 2, y);
		this.addRenderableWidget(title);
		for (PlayerContext destination : destinations) {
			y += ROW;
			Component name = destination.tag().append("  ").append(Component.literal(destination.name()).withColor(0xFFFFFF));
			this.addRenderableWidget(button(name, left, y, () -> this.go(destination)));
		}

		this.addRenderableWidget(button(CommonComponents.GUI_CANCEL, left, y + ROW, this::onClose));
	}

	private static Button button(final Component text, final int x, final int y, final Runnable action) {
		return Button.builder(text, pressed -> action.run()).bounds(x, y, WIDTH, 20).build();
	}

	private void go(final PlayerContext destination) {
		this.minecraft.gui.setScreen(null);
		Reunion.go(this.minecraft, this.player, destination);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
