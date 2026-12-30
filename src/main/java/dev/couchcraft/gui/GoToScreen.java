package dev.couchcraft.gui;

import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.Reunion;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Who to go to, when there is more than one. */
public final class GoToScreen extends QuestionScreen {
	private final Screen parent;
	private final PlayerContext player;

	public GoToScreen(final Screen parent, final PlayerContext player) {
		super(Component.translatable("couchcraft.goto.title"));
		this.parent = parent;
		this.player = player;
	}

	@Override
	List<Answer> answers() {
		return Reunion.destinations(this.player).stream().map(this::goingTo).toList();
	}

	private Answer goingTo(final PlayerContext destination) {
		return new Answer(destination.tag().append("  ").append(Component.literal(destination.name()).withColor(0xFFFFFF)), () -> {
			this.minecraft.gui.setScreen(null);
			Reunion.go(this.minecraft, this.player, destination);
		});
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}
}
