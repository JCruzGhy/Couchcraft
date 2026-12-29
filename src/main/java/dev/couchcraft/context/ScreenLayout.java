package dev.couchcraft.context;

import com.mojang.blaze3d.platform.Window;
import com.mojang.logging.LogUtils;
import dev.couchcraft.config.CouchConfig;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Which {@link ScreenPart} of the window each player has. */
public final class ScreenLayout {
	/** The parts are given out in this order: slot order unless someone moved. */
	static final Comparator<PlayerContext> ORDER = Comparator.<PlayerContext>comparingInt(player -> player.screenOrder)
		.thenComparingInt(player -> player.slot);
	private static final Logger LOGGER = LogUtils.getLogger();

	/** Who has the whole window for a while, with the others still playing out of sight. */
	private static @Nullable PlayerContext alone;
	private static boolean dirty = true;
	private static int lastWidth = -1;
	private static int lastHeight = -1;
	private static int lastGuiScaleOption = -1;

	private ScreenLayout() {
	}

	/** The parts the window has now. Each belongs to the player at the same place in {@link #players()}. */
	public static List<ScreenPart> parts() {
		return partsFor(Couch.contexts().size());
	}

	private static List<ScreenPart> partsFor(final int players) {
		return ScreenPart.forPlayers(players, CouchConfig.get().twoPlayerLayout, CouchConfig.get().threePlayerLayout);
	}

	/** Everyone, in the order of their {@link #parts()}. */
	public static List<PlayerContext> players() {
		return Couch.contexts().stream().sorted(ORDER).toList();
	}

	public static ScreenPart partOf(final PlayerContext player) {
		return parts().get(players().indexOf(player));
	}

	/**
	 * Gives {@code player} the part at {@code index}, and theirs to whoever had it. Only the parts change hands: slots, colors,
	 * pads, profiles and the keyboard stay with their players.
	 */
	public static void move(final PlayerContext player, final int index) {
		List<PlayerContext> order = players();
		int from = order.indexOf(player);
		if (from < 0 || index < 0 || index >= order.size() || index == from) {
			return;
		}

		swap(order, from, index);
		LOGGER.info("[Couchcraft] P{} and P{} swapped screens", player.slot + 1, order.get(index).slot + 1);
		markDirty();
	}

	/** @param order every player, in the order of their parts */
	static void swap(final List<PlayerContext> order, final int a, final int b) {
		// Renumber first, so equal orders (a slot refilled after someone moved) can't make the swap a no-op.
		for (int i = 0; i < order.size(); i++) {
			order.get(i).screenOrder = i;
		}

		order.get(a).screenOrder = b;
		order.get(b).screenOrder = a;
	}

	/** Gives {@code player} the whole window until one of the others touches their controller, or anybody comes or goes. */
	public static void giveWindowTo(final PlayerContext player) {
		if (Couch.isSplit()) {
			alone = player;
			dirty = true;
		}
	}

	/** Somebody out of sight is back, or who is here has changed. */
	public static void share() {
		if (alone != null) {
			alone = null;
			dirty = true;
		}
	}

	/** Whether {@code player} is playing out of sight, because someone else has the whole window. */
	public static boolean isHidden(final PlayerContext player) {
		return alone != null && alone != player;
	}

	/** Players, their order or the two-player layout changed: lay everything out again before the next frame. */
	public static void markDirty() {
		dirty = true;
	}

	/** Lays the players out if anything changed since the last time. Runs in the resting state, on the real window. */
	static void update(final Minecraft minecraft) {
		Window window = minecraft.getWindow();
		int width = window.getWidth();
		int height = window.getHeight();
		int guiScaleOption = minecraft.options.guiScale().get();
		if (!dirty && width == lastWidth && height == lastHeight && guiScaleOption == lastGuiScaleOption) {
			return;
		}

		dirty = false;
		lastWidth = width;
		lastHeight = height;
		lastGuiScaleOption = guiScaleOption;
		if (width <= 0 || height <= 0) {
			return;
		}

		if (Couch.isSplit()) {
			split(minecraft);
		} else {
			giveWholeWindow(minecraft, Couch.primary());
		}
	}

	private static void split(final Minecraft minecraft) {
		List<PlayerContext> players = players();
		List<ScreenPart> parts = parts();
		for (int i = 0; i < players.size(); i++) {
			PlayerContext player = players.get(i);
			player.viewport = viewport(minecraft, player == alone ? ScreenPart.FULL : parts.get(i));
			player.frame = frame(minecraft, player.viewport);
		}

		Couch.forEachPlayer(() -> {
			Screen screen = minecraft.gui.screen();
			if (screen != null) {
				screen.resize(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
			}

			minecraft.mouseHandler.setIgnoreFirstMove();
		});
	}

	private static void giveWholeWindow(final Minecraft minecraft, final PlayerContext player) {
		boolean wasSplit = player.frame != null;
		// The next split starts from slot order, not from an old arrangement.
		player.screenOrder = 0;
		player.viewport = viewport(minecraft, ScreenPart.FULL);
		player.frame = null;
		if (wasSplit) {
			// Vanilla measures the real window and their screen again.
			minecraft.resizeGui();
		}
	}

	/** The window a new guest in {@code slot} will have, before they are one of the players. */
	static VirtualWindow.Frame frameForNew(final Minecraft minecraft, final int slot) {
		// A guest starts with screenOrder == slot (see ORDER).
		long index = Couch.contexts().stream().filter(player -> player.screenOrder < slot || player.screenOrder == slot && player.slot < slot).count();
		return frame(minecraft, viewport(minecraft, partsFor(Couch.contexts().size() + 1).get((int)index)));
	}

	private static Viewport viewport(final Minecraft minecraft, final ScreenPart part) {
		return part.in(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight());
	}

	private static VirtualWindow.Frame frame(final Minecraft minecraft, final Viewport viewport) {
		Window window = minecraft.getWindow();
		int scale = VirtualWindow.Frame.calculateScale(viewport.width(), viewport.height(), minecraft.options.guiScale().get(), minecraft.isEnforceUnicode());
		return VirtualWindow.Frame.of(
			viewport, (double)window.getScreenWidth() / window.getWidth(), (double)window.getScreenHeight() / window.getHeight(), scale
		);
	}
}
