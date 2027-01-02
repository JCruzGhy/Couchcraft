package dev.couchcraft.context;

import com.mojang.logging.LogUtils;
import dev.couchcraft.input.DeviceKey;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.input.PadButton;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Who plays with each controller, and what the buttons of a free one do. */
public final class PadOwners {
	private static final Logger LOGGER = LogUtils.getLogger();

	private PadOwners() {
	}

	static void update(final Minecraft minecraft) {
		// SDL can report a replacement with START already down in the same poll as the loss.
		for (PlayerContext player : Couch.contexts()) {
			if (player.pad != null && !player.pad.isConnected()) {
				LOGGER.info("[Couchcraft] Controller for {} disconnected", player.name());
				Gamepad lost = player.pad;
				detach(player);
				player.lostPad = true;
				LostControllers.lost(minecraft, player, lost);
			}
		}

		for (Gamepad pad : Gamepads.connected()) {
			if (pad.isActive()) {
				// Vanilla only counts keyboard/mouse as activity and throttles to 30 (then 10) FPS when "AFK".
				minecraft.getFramerateLimitTracker().onInputReceived();
			}

			if (pad.owner() == null) {
				offer(minecraft, pad);
			} else if (ScreenLayout.isHidden(pad.owner()) && pad.anyPressed().isPresent()) {
				// Only to come back: they can't see what else it would do.
				pad.consumeAll();
				ScreenLayout.share();
			}
		}
	}

	/** Whether a world of our own is on its way, from the moment it was chosen until P1 is in it. */
	public static boolean isWorldLoading(final Minecraft minecraft) {
		Screen screen = minecraft.gui.screen();
		return screen instanceof LevelLoadingScreen || minecraft.level == null && (minecraft.hasSingleplayerServer() || screen instanceof GenericMessageScreen);
	}

	private static void offer(final Minecraft minecraft, final Gamepad pad) {
		PlayerContext loser = whoLost(Couch.contexts(), pad.deviceKey(), pad.hasJustConnected());
		if (loser != null) {
			attach(loser, pad);
			return;
		}

		PlayerContext primary = Couch.primary();
		boolean loading = isWorldLoading(minecraft);
		boolean inCouchWorld = minecraft.player != null && minecraft.hasSingleplayerServer();
		if (minecraft.player != null && !loading && pad.isWaitingToJoin()) {
			pad.setWaitingToJoin(false);
			if (inCouchWorld) {
				Guests.beginJoin(minecraft, pad);
			}
		} else if (pad.pressed(PadButton.START) && (loading || minecraft.level == null && primary.pad != null)) {
			// They come in as soon as there is a world. Pressing it again changes their mind.
			pad.setWaitingToJoin(!pad.isWaitingToJoin());
		} else if (pad.pressed(PadButton.START) && inCouchWorld) {
			PlayerContext waiting = LostControllers.waitingFor().orElseGet(() -> guestWaitingFor(pad));
			if (waiting != null) {
				attach(waiting, pad);
			} else {
				Guests.beginJoin(minecraft, pad);
			}
		} else if (pad.pressed(PadButton.BACK)) {
			// BACK on any free pad hands it to P1, also when P1 already has one: P1 switches controllers and the
			// old pad becomes free. The keyboard and mouse keep working for P1 either way.
			attach(primary, pad);
		} else if (primary.pad == null && pad.anyPressed().isPresent() && !inCouchWorld) {
			// Outside a couch world (title screen, remote server) any button claims a pad for a padless P1.
			attach(primary, pad);
		}
	}

	/**
	 * The player who gets that controller back just by connecting it. Not if they were left without it on purpose.
	 *
	 * @param justConnected one that was already there can look like the one they lost, but isn't
	 */
	static @Nullable PlayerContext whoLost(final List<PlayerContext> players, final String deviceKey, final boolean justConnected) {
		return whoLost(players, deviceKey::equals)
			.or(() -> justConnected ? whoLost(players, lost -> DeviceKey.canBeSame(lost, deviceKey)) : Optional.empty())
			.orElse(null);
	}

	private static Optional<PlayerContext> whoLost(final List<PlayerContext> players, final Predicate<String> device) {
		return players.stream().filter(player -> player.lostPad && player.lastDevice != null && device.test(player.lastDevice)).findFirst();
	}

	/** The guest without a controller who gets {@code pad} by pressing START, if any. */
	public static @Nullable PlayerContext guestWaitingFor(final Gamepad pad) {
		return guestWaitingFor(Couch.contexts(), pad.deviceKey());
	}

	/** Whoever last played with that controller, or else the first guest without one. */
	static @Nullable PlayerContext guestWaitingFor(final List<PlayerContext> players, final String deviceKey) {
		List<PlayerContext> waiting = players.stream().filter(player -> !player.primary && player.pad == null).toList();
		return waiting.stream()
			.filter(player -> deviceKey.equals(player.lastDevice))
			.findFirst()
			.or(() -> waiting.stream().findFirst())
			.orElse(null);
	}

	/** Gives {@code player} a free controller. The one they had becomes free. */
	static void attach(final PlayerContext player, final Gamepad pad) {
		detach(player);
		player.pad = pad;
		player.lastDevice = pad.deviceKey();
		player.badgeSince = System.currentTimeMillis();
		pad.claim(player);
		pad.consumeAll();
		LOGGER.info("[Couchcraft] {} is now using controller '{}'", player.name(), pad.name());
	}

	static void detach(final PlayerContext player) {
		player.lostPad = false;
		player.missingPad = null;
		if (player.pad != null) {
			player.pad.release();
			player.pad = null;
		}
	}

	/** Those that someone who isn't playing yet could come in with. */
	public static List<Gamepad> free() {
		return Gamepads.connected().stream().filter(PadOwners::isFree).toList();
	}

	static boolean isFree(final Gamepad pad) {
		return pad.isConnected() && pad.owner() == null;
	}

	/** What it means for the others that {@code player} takes that controller. */
	public static PadChange change(final PlayerContext player, final Gamepad pad) {
		return PadChange.of(player, player.pad != null, pad.owner());
	}

	/** Whether {@code player} can have that controller, or none, and everybody still has something to play with. */
	public static boolean allows(final PlayerContext player, final @Nullable Gamepad pad) {
		return pad == null ? player.primary : pad.isConnected() && change(player, pad) != PadChange.LEAVES_OUT;
	}

	/** Gives {@code player} that controller, or none. If someone else has it, the two swap. Only if it is {@linkplain #allows allowed}. */
	public static void assign(final PlayerContext player, final @Nullable Gamepad pad) {
		Gamepad previous = player.pad;
		if (pad == previous || !Couch.contexts().contains(player) || !allows(player, pad)) {
			return;
		}

		detach(player);
		if (pad == null) {
			LOGGER.info("[Couchcraft] {} no longer uses a controller", player.name());
			return;
		}

		PlayerContext other = pad.owner();
		if (other != null) {
			detach(other);
			if (previous != null) {
				attach(other, previous);
			}
		}

		attach(player, pad);
	}
}
