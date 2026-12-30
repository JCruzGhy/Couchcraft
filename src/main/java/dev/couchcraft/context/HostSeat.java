package dev.couchcraft.context;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.config.SharedWorld;
import dev.couchcraft.gui.CouchToast;
import dev.couchcraft.gui.WhoPlaysScreen;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * P1's place: the one with the keyboard and the first part of the window, who opens the worlds. Any profile can take it for as long as
 * a world is open. Without one it is the Minecraft account's, also on the servers of others.
 */
public final class HostSeat {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** For the world that is about to open, or null for the account. */
	private static @Nullable Profile chosen;
	/** Whether the world that is about to be created is shared, or null for what the settings say. */
	private static @Nullable Boolean shareNew;

	private HostSeat() {
	}

	/**
	 * Goes on with {@code open} once it is known who will play: because someone says it, or because the settings do.
	 *
	 * @param world its folder, or null for a new one
	 */
	public static void ask(final Minecraft minecraft, final @Nullable Path world, final Runnable open, final Runnable cancel) {
		boolean shared = world == null ? sharesNew() : SharedWorld.isMarked(world);
		Optional<Profile> known = shared ? Optional.empty() : whoPlaysByDefault();
		known.ifPresentOrElse(
			profile -> openAs(profile, open),
			() -> minecraft.gui.setScreen(new WhoPlaysScreen(profile -> openAs(profile, open), cancel))
		);
	}

	/** Who opens the worlds that don't ask. Empty if all of them do, also when that profile has been deleted. */
	public static Optional<Profile> whoPlaysByDefault() {
		CouchConfig config = CouchConfig.get();
		if (config.askWhoPlays) {
			return Optional.empty();
		}

		return Optional.ofNullable(config.whoPlays == null ? Profiles.get().account() : Profiles.get().byId(config.whoPlays));
	}

	/** The settings decide, until somebody says otherwise for that world. */
	public static boolean sharesNew() {
		return shareNew != null ? shareNew : CouchConfig.get().askWhoPlays;
	}

	public static void shareNew(final boolean shared) {
		shareNew = shared;
	}

	private static void openAs(final Profile profile, final Runnable open) {
		chosen = profile;
		open.run();
	}

	/** Whoever was going to play doesn't any more, because the world could not be opened, or was not created. */
	public static void forget() {
		chosen = null;
		shareNew = null;
	}

	/** A world is opening, with nobody in the one before. */
	public static void take(final Minecraft minecraft, final Path world, final boolean isNew) {
		if (isNew && sharesNew() && !SharedWorld.mark(world, true)) {
			CouchToast.show(minecraft, CouchConfig.saveFailure());
		}

		shareNew = null;
		if (!Couch.ready()) {
			return;
		}

		Profile profile = chosen != null ? chosen : Profiles.get().account();
		chosen = null;
		LOGGER.info("[Couchcraft] {} opens the world", profile.name());
		give(minecraft, profile);
	}

	static void give(final Minecraft minecraft, final Profile profile) {
		PlayerContext host = Couch.primary();
		host.playAs(profile);
		if (!Profiles.get().markPlayed(profile, host.pad != null ? host.pad.deviceKey() : null)) {
			CouchToast.show(minecraft, Profiles.saveFailure());
		}
	}

	/** Saves it and goes back to the title, with everyone who is in. */
	public static void closeWorld(final Minecraft minecraft) {
		Guests.removeAll(minecraft);
		minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
	}

	/** The game too, without going through the title. */
	public static void closeGame(final Minecraft minecraft) {
		closeWorld(minecraft);
		minecraft.stop();
	}

	/** The world has closed. */
	public static void leave() {
		HostRelay.cancel();
		if (Couch.ready()) {
			Couch.primary().playAs(Profiles.get().account());
		}
	}

	/** Whether somebody other than the account has it. */
	public static boolean isTakenByProfile() {
		return Couch.ready() && !Couch.primary().profile().isAccount();
	}

	/** Who the server has to take for its owner. */
	public static GameProfile gameProfile(final GameProfile account) {
		return isTakenByProfile() ? Couch.primary().profile().gameProfile() : account;
	}
}
