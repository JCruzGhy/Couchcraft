package dev.couchcraft.gui;

import dev.couchcraft.context.HostRelay;
import dev.couchcraft.context.HostSeat;
import dev.couchcraft.context.PlayerContext;
import java.util.List;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

/** P1 saves and quits with somebody else in the world, who may want to go on. */
public final class LeaveWorldScreen extends QuestionScreen {
	private final PlayerContext heir;

	/** @param heir who would go on */
	public LeaveWorldScreen(final PlayerContext heir) {
		super(Component.translatable("couchcraft.leave.title"));
		this.heir = heir;
	}

	@Override
	List<Answer> answers() {
		return List.of(
			new Answer(Component.translatable("couchcraft.leave.alone", this.heir.name()), this::leaveAlone),
			new Answer(Component.translatable("couchcraft.leave.everyone"), () -> HostSeat.closeWorld(this.minecraft)),
			new Answer(Component.translatable("couchcraft.menu.close_game"), () -> HostSeat.closeGame(this.minecraft))
		);
	}

	private void leaveAlone() {
		this.minecraft.gui.setScreen(null);
		HostRelay.request(this.heir);
	}

	/** To a new one: vanilla's turns off the button that was pressed. */
	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(new PauseScreen(true));
	}
}
