package dev.couchcraft.context;

import dev.couchcraft.gui.LostControllerScreen;
import dev.couchcraft.input.Gamepad;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Stops the game while someone who was playing is left without their controller, so nothing happens to them meanwhile. It goes on when
 * the controller is back, they get another one, they leave, or somebody decides not to wait.
 */
public final class LostControllers {
	/** P1 has a keyboard too. If their controller had been idle for this long, it only went to sleep. */
	private static final long IDLE_MILLIS = 60_000L;

	private LostControllers() {
	}

	/** Not for whoever is out of sight: they are away, so theirs has only gone to sleep. */
	static void lost(final Minecraft minecraft, final PlayerContext player, final Gamepad pad) {
		if (canStop(minecraft) && player.isInWorld() && !ScreenLayout.isHidden(player) && (!player.primary || pad.wasActiveInLast(IDLE_MILLIS))) {
			player.missingPad = pad;
		}
	}

	/** Open to LAN, the game goes on for the others, as when someone pauses. */
	private static boolean canStop(final Minecraft minecraft) {
		return minecraft.hasSingleplayerServer() && !minecraft.getSingleplayerServer().isPublished();
	}

	/** The first player the game is waiting for, if any. */
	public static Optional<PlayerContext> waitingFor() {
		return Couch.contexts().stream().filter(player -> player.missingPad != null).findFirst();
	}

	public static boolean isWaiting() {
		return waitingFor().isPresent();
	}

	/** They stay in the game, and still get their controller back if it reconnects. */
	public static void stopWaiting() {
		Couch.contexts().forEach(player -> player.missingPad = null);
	}

	/** Everyone who isn't in a menu sees why the game has stopped. Runs in the resting state. */
	static void update(final Minecraft minecraft) {
		if (isWaiting() && !canStop(minecraft)) {
			stopWaiting();
		}

		boolean waiting = isWaiting();
		Couch.forEachPlayer(() -> {
			Screen screen = minecraft.gui.screen();
			if (waiting && screen == null && minecraft.player != null) {
				minecraft.gui.setScreen(new LostControllerScreen());
			} else if (!waiting && screen instanceof LostControllerScreen) {
				minecraft.gui.setScreen(null);
			}
		});
	}
}
