package dev.couchcraft.context;

import com.mojang.logging.LogUtils;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.KeyboardShortcuts;
import dev.couchcraft.profile.PlayerColor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Every couch player, and whose state is live on the {@link Minecraft} singleton.
 * <p>
 * The resting state, outside of any {@link #enter} scope, is always the primary player with no virtual window,
 * which is exactly vanilla. Everything Couchcraft does happens inside short, nested scopes.
 */
public final class Couch {
	public static final int MAX_PLAYERS = 4;
	private static final Logger LOGGER = LogUtils.getLogger();
	/** In slot order, so the primary player is the first. */
	private static final List<PlayerContext> CONTEXTS = new ArrayList<>();
	private static @Nullable PlayerContext current;

	private Couch() {
	}

	public static boolean ready() {
		return !CONTEXTS.isEmpty();
	}

	/** Called at the top of every frame, in the resting state. */
	public static void frameStart(final Minecraft minecraft) {
		if (!ready()) {
			if (!minecraft.isGameLoadFinished()) {
				return;
			}

			current = PlayerContext.primary(minecraft);
			CONTEXTS.add(current);
			LOGGER.info("[Couchcraft] Ready. Press START on a controller in a singleplayer world to join.");
		}

		Guests.processRequests();
		Guests.update(minecraft);
		HostRelay.update(minecraft);
		Gamepads.poll(minecraft.isWindowActive() || CouchConfig.get().padsInBackground);
		PadOwners.update(minecraft);
		LostControllers.update(minecraft);
		KeyboardShortcuts.poll(minecraft);
		ScreenLayout.update(minecraft);
		shareColors();
		forEachPlayer(() -> current.controller.frame(minecraft));
	}

	// ---------------------------------------------------------------- players

	public static List<PlayerContext> contexts() {
		return Collections.unmodifiableList(CONTEXTS);
	}

	public static PlayerContext primary() {
		return CONTEXTS.getFirst();
	}

	public static boolean isSplit() {
		return CONTEXTS.size() > 1;
	}

	static void add(final PlayerContext guest) {
		CONTEXTS.add(guest);
		CONTEXTS.sort(Comparator.comparingInt(context -> context.slot));
		ScreenLayout.share();
	}

	static void remove(final PlayerContext guest) {
		CONTEXTS.remove(guest);
		ScreenLayout.share();
	}

	/** Every frame: who is here changes, and so does the color of a profile. */
	private static void shareColors() {
		List<PlayerColor> colors = PlayerColor.share(CONTEXTS.stream().map(player -> player.profile() == null ? null : player.profile().color()).toList());
		for (int i = 0; i < colors.size(); i++) {
			CONTEXTS.get(i).setColor(colors.get(i));
		}
	}

	// ---------------------------------------------------------------- scopes

	public static @Nullable PlayerContext current() {
		return current;
	}

	/** True while a guest's state is live on the singleton. */
	public static boolean isGuestActive() {
		return current != null && !current.primary;
	}

	/** Makes {@code context} live on the singleton (and its viewport the window) until the scope closes. Nestable. */
	public static Scope enter(final PlayerContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		PlayerContext previous = current;
		VirtualWindow.Frame previousFrame = VirtualWindow.active();
		if (previous != context) {
			if (previous != null) {
				previous.saveFrom(minecraft);
			}

			context.loadInto(minecraft);
			current = context;
		}

		VirtualWindow.set(isSplit() ? context.frame : null);
		return new Scope(previous, previousFrame);
	}

	public static final class Scope implements AutoCloseable {
		private final @Nullable PlayerContext previous;
		private final VirtualWindow.@Nullable Frame previousFrame;

		private Scope(final @Nullable PlayerContext previous, final VirtualWindow.@Nullable Frame previousFrame) {
			this.previous = previous;
			this.previousFrame = previousFrame;
		}

		@Override
		public void close() {
			Minecraft minecraft = Minecraft.getInstance();
			if (this.previous != null && current != this.previous) {
				current.saveFrom(minecraft);
				this.previous.loadInto(minecraft);
				current = this.previous;
			}

			// If the last guest left inside this scope, there is only the real window to go back to.
			VirtualWindow.set(isSplit() ? this.previousFrame : null);
		}
	}

	/** Runs {@code action} once per player, each inside their own scope. Without guests it just runs it. */
	public static void forEachPlayer(final Runnable action) {
		asPrimary(action);
		forEachGuest(action);
	}

	/** Runs {@code action} for every guest, each inside their own scope. */
	public static void forEachGuest(final Runnable action) {
		for (PlayerContext context : List.copyOf(CONTEXTS)) {
			if (!context.primary && !context.isGone()) {
				try (Scope ignored = enter(context)) {
					action.run();
				}
			}
		}
	}

	/** Like {@link #forEachGuest}, for what only matters to those who can be seen. */
	public static void forEachVisibleGuest(final Runnable action) {
		forEachGuest(() -> {
			if (!ScreenLayout.isHidden(current)) {
				action.run();
			}
		});
	}

	/** Runs {@code action} as the primary player, inside its viewport when split. */
	public static void asPrimary(final Runnable action) {
		if (!isSplit()) {
			action.run();
			return;
		}

		try (Scope ignored = enter(primary())) {
			action.run();
		}
	}

	/** {@code action} as whoever is live now, for when it runs later. */
	public static Runnable forWhoeverIsLive(final Runnable action) {
		return forPlayer(current, action);
	}

	/** {@code action} as {@code player}, for when it runs later in the resting state. If they have left by then, it runs for nobody in particular. */
	public static Runnable forPlayer(final @Nullable PlayerContext player, final Runnable action) {
		if (player == null || player.primary) {
			return action;
		}

		return () -> {
			if (player.isGone()) {
				action.run();
				return;
			}

			try (Scope ignored = enter(player)) {
				action.run();
			}
		};
	}

	// ---------------------------------------------------------------- the whole couch

	/** Pausing is a vote, except when somebody has lost their controller. */
	public static boolean isPausing() {
		return LostControllers.isWaiting() || CONTEXTS.stream().allMatch(context -> context.gui.isPausing());
	}

	/** Guests' renderers aren't registered with the resource manager: this passes them its reloads (F3+T, changing packs). */
	public static void reloadResources(final Minecraft minecraft) {
		CONTEXTS.forEach(context -> context.reloadResources(minecraft));
	}
}
