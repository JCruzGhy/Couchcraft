package dev.couchcraft.gui;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.ScreenLayout;
import dev.couchcraft.context.ScreenPart;
import dev.couchcraft.context.Viewport;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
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
	private final List<PlayerContext> originalOrder = ScreenLayout.players();
	private final List<ScreenPart> originalParts = ScreenLayout.parts();
	private @Nullable AbstractWidget currentPart;

	public ScreenSelectScreen(final Screen parent, final PlayerContext player) {
		super(Component.translatable("couchcraft.settings.choose_screen", player.name()));
		this.parent = parent;
		this.player = player;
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

		List<PlayerContext> players = ScreenLayout.players();
		List<ScreenPart> parts = ScreenLayout.parts();
		for (int i = 0; i < players.size(); i++) {
			int screen = i;
			Viewport place = parts.get(i).in(mapWidth, mapHeight);
			Button button = Button.builder(label(parts.get(i), players.get(i)), pressed -> this.choose(screen))
				.bounds(left + place.x(), top + place.y(), place.width(), place.height())
				.build();
			this.addRenderableWidget(button);
			if (players.get(i) == this.player) {
				this.currentPart = button;
			}
		}

		int half = (mapWidth - MARGIN) / 2;
		this.addRenderableWidget(
			Button.builder(Component.translatable("couchcraft.settings.whole_window"), button -> this.takeWholeWindow())
				.bounds(left, top + mapHeight + MARGIN, half, ROW)
				.tooltip(Tooltip.create(Component.translatable("couchcraft.settings.whole_window_hint")))
				.build()
		);
		this.addRenderableWidget(
			Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose())
				.bounds(left + mapWidth - half, top + mapHeight + MARGIN, half, ROW)
				.build()
		);
	}

	private static Component label(final ScreenPart part, final PlayerContext holder) {
		return Component.empty().append(part.label()).append(" · ").append(holder.tag());
	}

	private void choose(final int screen) {
		if (this.stillValid()) {
			ScreenLayout.move(this.player, screen);
		}

		this.onClose();
	}

	/** Straight back to the game, which is what it's for. */
	private void takeWholeWindow() {
		if (this.stillValid()) {
			this.minecraft.gui.setScreen(null);
			ScreenLayout.giveWindowTo(this.player);
		} else {
			this.onClose();
		}
	}

	/** A controller can confirm before the next tick, even after a slot has been refilled. */
	private boolean stillValid() {
		return Couch.isSplit() && !this.player.isGone() && this.originalOrder.equals(ScreenLayout.players())
			&& this.originalParts.equals(ScreenLayout.parts());
	}

	@Override
	public void tick() {
		if (!this.stillValid()) {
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
