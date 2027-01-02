package dev.couchcraft.dev;

import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Plays a {@link Suite} in a test world with virtual controllers, checks what happens and closes the game, with an error if a check
 * failed. Does nothing without {@code -Dcouchcraft.devWorld} (see {@code build.gradle}).
 */
public final class Harness {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final long SLOW_FRAME_MILLIS = 100L;
	private static final long SMOOTH_MILLIS = 2_000L;
	private static final Script SCRIPT = new Script();

	private static final @Nullable TestWorld WORLD = TestWorld.fromProperties();
	/** What to run once the host is in the test world; null when there is nothing left to start. */
	private static @Nullable Suite nextSuite = WORLD == null ? null : Suite.fromProperties();
	private static boolean worldRequested;
	/** Opens the world itself, from the title screen, frame by frame. */
	private static @Nullable AtTheTitle wayBack;
	private static @Nullable Consumer<Minecraft> whenClosed;
	private static int guestsToAdd = Integer.getInteger("couchcraft.devGuests", 0);
	/** Whether the game has to close by itself now. */
	private static boolean closing;
	private static long lastFrame;
	private static long smoothSince;

	private Harness() {
	}

	/** Whether this game is for a script, from when it opens. */
	public static boolean isPlaying() {
		return WORLD != null;
	}

	/** Called at the start of every frame, in the resting state. */
	public static void frame(final Minecraft minecraft) {
		if (!Couch.ready()) {
			return;
		}

		if (LanFriend.isThisGame()) {
			LanFriend.frame(minecraft);
			return;
		}

		addGuests(minecraft);
		if (WORLD != null) {
			watchFrameRate();
			run(minecraft, WORLD);
		}

		Arrivals.frame();
	}

	/** Without a script: {@code -PcouchGuests=N} adds N guests once the host is in a world. */
	private static void addGuests(final Minecraft minecraft) {
		if (guestsToAdd > 0 && minecraft.player != null && minecraft.gui.screen() == null) {
			guestsToAdd--;
			Players.addGuest();
		}
	}

	private static void watchFrameRate() {
		long now = Util.getMillis();
		if (now - lastFrame >= SLOW_FRAME_MILLIS) {
			smoothSince = now;
		}

		lastFrame = now;
		FrameTimes.record();
	}

	private static void run(final Minecraft minecraft, final TestWorld world) {
		IntegratedServer server = minecraft.getSingleplayerServer();
		if (SCRIPT.isRunning()) {
			SCRIPT.tick(server, Util.getMillis());
			if (!SCRIPT.isRunning() && nextSuite == null) {
				finish();
			}
		} else if (nextSuite != null) {
			if (whenClosed != null && server == null && minecraft.gui.screen() instanceof TitleScreen) {
				whenClosed.accept(minecraft);
				whenClosed = null;
			}

			if (wayBack != null && whenClosed == null) {
				wayBack.run();
			}

			// Any menu will do (first launch shows accessibility onboarding instead of the title screen).
			if (!worldRequested && minecraft.level == null && minecraft.gui.overlay() == null && minecraft.gui.screen() != null) {
				worldRequested = true;
				if (!world.open(minecraft, nextSuite)) {
					finish();
				}
			} else if (whenClosed == null && server != null && minecraft.player != null && minecraft.gui.screen() == null) {
				start(minecraft, server, world, nextSuite);
			}
		}
	}

	private static void start(final Minecraft minecraft, final IntegratedServer server, final TestWorld world, final Suite suite) {
		if (!world.isOpenOn(server)) {
			Checks.fail("script-world", "another world was opened, so nothing will run in it", null);
			finish();
			return;
		}

		if (!world.markIfNew(minecraft.player.blockPosition())) {
			Checks.fail("script-world", "missing or invalid test world marker", null);
			finish();
			return;
		}

		LOGGER.info("[Couchcraft/dev] Host in world, starting script");
		nextSuite = null;
		SCRIPT.start(suite.steps(), server, Util.getMillis());
	}

	/**
	 * The script is leaving the test world on purpose: {@code way} opens it again, and it goes on with {@code suite}.
	 *
	 * @param check what to look at once it's closed
	 */
	static void comeBack(final AtTheTitle way, final Suite suite, final Consumer<Minecraft> check) {
		SCRIPT.stop();
		wayBack = way;
		whenClosed = check;
		nextSuite = suite;
	}

	/** The script ends when the game closes by itself, because somebody is about to press the button for that. */
	static void expectClosing() {
		SCRIPT.stop();
		closing = true;
	}

	/** Called when the game is going to close. */
	public static void onClosing(final Minecraft minecraft) {
		if (closing) {
			Checks.check("closes-with-the-world-saved", minecraft.level == null && minecraft.getSingleplayerServer() == null, "no world is open");
			finish();
		}
	}

	/**
	 * Out of the world first, as people do. The game can save it while it exits too, but Xaero's World Map may be waiting then for the thread
	 * that exits, and nobody ever finished.
	 */
	private static void finish() {
		VirtualPad.detachAll();
		RealInput.releaseAll();
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null) {
			try {
				minecraft.disconnectWithProgressScreen();
			} catch (RuntimeException e) {
				Checks.fail("closing-the-world", "it threw", e);
			}
		}

		Checks.logSummary();
		System.exit(Checks.anyFailed() ? 1 : 0);
	}

	// ---------------------------------------------------------------- for the suites

	/** Runs a command in the test world, and only there. */
	static void command(final String command) {
		IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server != null && SCRIPT.isRunningOn(server)) {
			server.execute(() -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command));
		}
	}

	/** Pauses the script until the condition holds (or the timeout passes, which is logged as a failed check). */
	static void holdUntil(final String label, final long timeoutMillis, final BooleanSupplier condition) {
		SCRIPT.waitUntil(label, timeoutMillis, condition, Util.getMillis());
	}

	/**
	 * Holds until every player has finished loading their world (the client told the server it has loaded) and frames have been
	 * smooth for {@link #SMOOTH_MILLIS}, counted from here.
	 */
	static void holdUntilStable(final String label, final long timeoutMillis) {
		smoothSince = Util.getMillis();
		holdUntil(label, timeoutMillis, () -> Couch.contexts().stream().allMatch(Harness::hasLoaded) && Util.getMillis() - smoothSince >= SMOOTH_MILLIS);
	}

	private static boolean hasLoaded(final PlayerContext context) {
		LocalPlayer player = context.player();
		return player != null && player.connection.hasClientLoaded();
	}
}
