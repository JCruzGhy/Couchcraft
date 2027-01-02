package dev.couchcraft.context;

import com.mojang.logging.LogUtils;
import dev.couchcraft.gui.ControllerGuideScreen;
import dev.couchcraft.gui.CouchToast;
import dev.couchcraft.gui.ProfileSelectScreen;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.net.GuestLogins;
import dev.couchcraft.net.LocalConnector;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import dev.couchcraft.render.Compositor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.IntStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Guests joining and leaving. Both change whose state can be live, so what is asked for in the middle of a frame (from a
 * screen, a packet or a controller) waits for the next one to start.
 */
public final class Guests {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final List<Runnable> REQUESTS = new ArrayList<>();
	/** Every connection a guest ever had, including those of guests who left, and that of a P1 who gave their place to another. */
	private static final Set<Connection> CONNECTIONS = Collections.newSetFromMap(new WeakHashMap<>());

	private Guests() {
	}

	/** For the start of the next frame. */
	static void request(final Runnable change) {
		REQUESTS.add(change);
	}

	/** Runs in the resting state. What a request asks for in turn waits for the next frame. */
	static void processRequests() {
		List<Runnable> requests = List.copyOf(REQUESTS);
		REQUESTS.clear();
		requests.forEach(Runnable::run);
	}

	// ---------------------------------------------------------------- who can join

	/** Why nobody else can join now, or null if someone can. */
	public static @Nullable Component seatProblem(final Minecraft minecraft) {
		if (!Couch.ready() || !minecraft.hasSingleplayerServer()) {
			return Component.translatable("couchcraft.join.no_world");
		}

		if (Couch.contexts().size() >= Couch.MAX_PLAYERS) {
			return Component.translatable("couchcraft.join.full", Couch.MAX_PLAYERS);
		}

		return null;
	}

	/** Why nobody can be brought in from a menu or the keyboard, or null if someone can: they need something to play with. */
	public static @Nullable Component addProblem(final Minecraft minecraft) {
		Component problem = seatProblem(minecraft);
		if (problem != null) {
			return problem;
		}

		return PadOwners.free().isEmpty() ? Component.translatable("couchcraft.join.no_free_controller") : null;
	}

	/** Why nobody can join as {@code profile} now, or null if someone can. */
	public static @Nullable Component profileProblem(final Minecraft minecraft, final Profile profile) {
		LocalPlayer host = Couch.ready() ? Couch.primary().player() : null;
		if (host == null || minecraft.getSingleplayerServer() == null) {
			return Component.translatable("couchcraft.join.no_world");
		}

		Component issue = Profiles.get().unavailable(profile);
		if (issue != null) {
			return issue;
		}

		// P1's client-side list is safe to read here. Login checks again on the server thread before admitting the guest.
		boolean sameName = host.connection.getOnlinePlayers().stream().anyMatch(info -> info.getProfile().name().equalsIgnoreCase(profile.name()));
		if (sameName || host.connection.getPlayerInfo(profile.id()) != null) {
			return Component.translatable("couchcraft.join.on_server", profile.name());
		}

		return null;
	}

	// ---------------------------------------------------------------- joining

	/** A free pad pressed START: the new player gets their screen straight away and picks who they are there. */
	static void beginJoin(final Minecraft minecraft, final Gamepad pad) {
		if (seatProblem(minecraft) != null) {
			return;
		}

		PlayerContext guest = create(minecraft);
		PadOwners.attach(guest, pad);
		try (Couch.Scope ignored = Couch.enter(guest)) {
			minecraft.gui.setScreen(new ProfileSelectScreen(
				null, guest, pad.deviceKey(), profile -> REQUESTS.add(() -> choose(minecraft, guest, profile)), () -> requestRemove(guest)
			));
		}

		LOGGER.info("[Couchcraft] Player {} is choosing a profile", guest.slot + 1);
	}

	/** Adds a guest who plays as {@code profile} with {@code pad}, if it is still free by then. */
	public static void requestAdd(final Profile profile, final Gamepad pad) {
		REQUESTS.add(() -> {
			Minecraft minecraft = Minecraft.getInstance();
			Component problem = PadOwners.isFree(pad) ? seatProblem(minecraft) : Component.translatable("couchcraft.join.controller_taken");
			if (problem != null) {
				CouchToast.show(minecraft, problem);
				return;
			}

			PlayerContext guest = create(minecraft);
			PadOwners.attach(guest, pad);
			choose(minecraft, guest, profile);
		});
	}

	/** Creates a guest's screen and engines, without logging in yet. */
	private static PlayerContext create(final Minecraft minecraft) {
		int slot = IntStream.range(1, Couch.MAX_PLAYERS)
			.filter(free -> Couch.contexts().stream().noneMatch(player -> player.slot == free))
			.findFirst()
			.orElseThrow();
		// The engines take their size from the window, so it is already the guest's own while they are created.
		PlayerContext guest;
		VirtualWindow.set(ScreenLayout.frameForNew(minecraft, slot));
		try {
			guest = PlayerContext.guest(minecraft, slot);
		} finally {
			VirtualWindow.set(null);
		}

		Couch.add(guest);
		ScreenLayout.markDirty();
		ScreenLayout.update(minecraft);
		return guest;
	}

	/** {@code guest} will play as {@code profile}. They come in when it is their turn. */
	private static void choose(final Minecraft minecraft, final PlayerContext guest, final Profile profile) {
		if (guest.stage() != GuestStage.CHOOSING) {
			return;
		}

		// The profile screen already says why; this is for the moment between choosing and getting here.
		Component problem = profileProblem(minecraft, profile);
		if (problem != null) {
			CouchToast.show(minecraft, problem);
			requestRemove(guest);
			return;
		}

		guest.take(profile);
		// Until they are in the world they need a screen: without one, vanilla takes for granted that there is a player.
		try (Couch.Scope ignored = Couch.enter(guest)) {
			minecraft.gui.setScreen(new GenericMessageScreen(Component.translatable("couchcraft.join.joining", guest.name())));
		}
	}

	/** Who can log in now. One at a time: Fabric API keeps "the" connection that is on its way in, and two at once throw each other out. */
	static Optional<PlayerContext> nextIn(final List<PlayerContext> players) {
		if (players.stream().anyMatch(player -> player.stage() == GuestStage.CONNECTING)) {
			return Optional.empty();
		}

		return players.stream().filter(player -> player.stage() == GuestStage.WAITING).findFirst();
	}

	/** Logs {@code guest} into the world: the server saves them under the fixed ID of their profile. */
	private static void connect(final Minecraft minecraft, final PlayerContext guest) {
		guest.advanceTo(GuestStage.CONNECTING);
		GuestLogins.add(guest.profile().gameProfile());
		if (!Profiles.get().markPlayed(guest.profile(), guest.pad != null ? guest.pad.deviceKey() : null)) {
			CouchToast.show(minecraft, Profiles.saveFailure());
		}

		Connection connection = LocalConnector.connect(minecraft, guest);
		guest.setConnection(connection);
		CONNECTIONS.add(connection);
		LOGGER.info("[Couchcraft] {} is joining as player {}", guest.name(), guest.slot + 1);
	}

	/** Notices who has got into the world, and lets the next one in. Runs in the resting state. */
	static void update(final Minecraft minecraft) {
		for (PlayerContext guest : Couch.contexts()) {
			if (guest.stage() == GuestStage.CONNECTING && guest.player() != null) {
				guest.advanceTo(GuestStage.PLAYING);
				LOGGER.info("[Couchcraft] {} is in the world", guest.name());
			}

			Profile profile = guest.profile();
			if (profile != null && !guest.guideShown && !profile.knowsController() && guest.isInWorld() && guest.pad != null && guest.gui.screen() == null) {
				showController(minecraft, guest, profile);
			}
		}

		if (!HostRelay.isRunning()) {
			nextIn(Couch.contexts()).ifPresent(guest -> connect(minecraft, guest));
		}
	}

	/** The first time someone plays with that profile. */
	private static void showController(final Minecraft minecraft, final PlayerContext guest, final Profile profile) {
		guest.guideShown = true;
		Component problem = Profiles.get().markKnowsController(profile);
		if (problem != null) {
			CouchToast.show(minecraft, problem);
		}

		try (Couch.Scope ignored = Couch.enter(guest)) {
			minecraft.gui.setScreen(new ControllerGuideScreen(null, profile.name(), guest.controls(), guest.pad.brand()));
		}
	}

	// ---------------------------------------------------------------- leaving

	/** Also safe from inside the guest's own scope. */
	public static void requestRemove(final PlayerContext guest) {
		REQUESTS.add(() -> remove(Minecraft.getInstance(), guest));
	}

	/** Show a late rejection on P1's surviving view. A deliberate removal may already have won the race. */
	public static void disconnected(final PlayerContext guest, final Component reason) {
		REQUESTS.add(() -> {
			if (!guest.isGone()) {
				Minecraft minecraft = Minecraft.getInstance();
				remove(minecraft, guest);
				CouchToast.show(minecraft, reason);
			}
		});
	}

	/** Leaves P1 alone with the real window, also from inside P1's scope: quitting starts from their menu. */
	public static void removeAll(final Minecraft minecraft) {
		for (PlayerContext player : List.copyOf(Couch.contexts())) {
			if (!player.primary) {
				remove(minecraft, player);
			}
		}

		VirtualWindow.set(null);
		ScreenLayout.update(minecraft);
	}

	static void remove(final Minecraft minecraft, final PlayerContext guest) {
		if (guest.isGone()) {
			return;
		}

		LOGGER.info("[Couchcraft] {} left", guest.name());
		Connection connection = guest.connection();
		try (Couch.Scope ignored = Couch.enter(guest)) {
			if (connection != null && connection.isConnected()) {
				connection.disconnect(Component.translatable("couchcraft.join.left"));
			}

			guest.leaveWorld(minecraft);
		}

		guest.advanceTo(GuestStage.GONE);
		Couch.remove(guest);
		if (connection != null) {
			GuestLogins.remove(guest.name());
		}

		PadOwners.detach(guest);
		guest.destroy();
		ScreenLayout.markDirty();
		if (!Couch.isSplit()) {
			Compositor.release();
		}
	}

	// ---------------------------------------------------------------- connections

	/** The guest playing through {@code connection}, or null if it's the host's or the guest left. */
	public static @Nullable PlayerContext byConnection(final Connection connection) {
		for (PlayerContext player : Couch.contexts()) {
			if (player.connection() == connection) {
				return player;
			}
		}

		return null;
	}

	/** What is still on its way through {@code connection} is for nobody, and losing it doesn't end the game. */
	static void abandon(final Connection connection) {
		CONNECTIONS.add(connection);
	}

	/** Whether it isn't P1's: it is a guest's, or whoever had it has already left. */
	public static boolean isGuestConnection(final @Nullable Connection connection) {
		return CONNECTIONS.contains(connection);
	}
}
