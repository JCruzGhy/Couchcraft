package dev.couchcraft.gui;

import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.Layouts;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.Viewport;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Which part of the window a player gets, as a small map of it. Choosing someone else's part swaps the two, and nobody
 * else moves. Nothing changes until something is chosen.
 */
public final class ScreenSelectScreen extends Screen implements CursorHint {
	private static final int MAP_WIDTH = 300;
	private static final int MAP_HEIGHT = 160;
	private static final int MARGIN = 10;
	private static final int ROW = 20;

	private final Screen parent;
	private final PlayerContext player;
	private @Nullable AbstractWidget currentPart;

	public ScreenSelectScreen(final Screen parent, final PlayerContext player) {
		super(Component.translatableWithFallback("couchcraft.screen.choose", "Screen for %s", player.name));
		this.parent = parent;
		this.player = player;
	}

	static Component positionName(final Layouts.ScreenName name) {
		return Component.translatableWithFallback("couchcraft.screen.position." + name.key(), name.fallback());
	}

	@Override
	protected void init() {
		int mapWidth = Math.min(MAP_WIDTH, this.width - 2 * MARGIN);
		int mapHeight = Math.min(MAP_HEIGHT, this.height - 2 * (ROW + 2 * MARGIN));
		int left = (this.width - mapWidth) / 2;
		int top = (this.height - mapHeight) / 2;

		StringWidget title = new StringWidget(this.title, this.font);
		title.setPosition((this.width - title.getWidth()) / 2, top - MARGIN - this.font.lineHeight);
		this.addRenderableWidget(title);

		List<PlayerContext> players = Couch.byScreen();
		Layouts.TwoPlayer twoPlayer = CouchConfig.get().twoPlayerLayout;
		List<Viewport> parts = Layouts.compute(players.size(), mapWidth, mapHeight, twoPlayer);
		List<Layouts.ScreenName> names = Layouts.screenNames(players.size(), twoPlayer);
		for (int i = 0; i < players.size(); i++) {
			int screen = i;
			Viewport part = parts.get(i);
			Button button = Button.builder(label(names.get(i), players.get(i)), pressed -> this.choose(screen))
				.bounds(left + part.x(), top + part.y(), part.width(), part.height())
				.build();
			this.addRenderableWidget(button);
			if (players.get(i) == this.player) {
				this.currentPart = button;
			}
		}

		this.addRenderableWidget(
			Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).bounds(left, top + mapHeight + MARGIN, mapWidth, ROW).build()
		);
	}

	private static Component label(final Layouts.ScreenName name, final PlayerContext holder) {
		return Component.empty()
			.append(positionName(name))
			.append(" · ")
			.append(Component.literal("P" + (holder.slot + 1)).withColor(holder.color() & 0xFFFFFF));
	}

	private void choose(final int screen) {
		Couch.moveToScreen(this.player, screen);
		this.onClose();
	}

	@Override
	public void tick() {
		if (this.player.isRemoved() || !Couch.isSplit()) {
			this.onClose();
		}
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	/** Their own part, so pressing A right away changes nothing. */
	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.currentPart;
	}
}
