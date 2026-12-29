package dev.couchcraft.context;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.net.LocalConnector;
import dev.couchcraft.profile.Profile;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * P1 leaves, and a guest takes their place in the same world, which stays open.
 * <p>
 * Vanilla closes a world when its owner leaves, so meanwhile it has none. Both leave it, which saves them, and once they are out the guest
 * comes back in as the owner, the way P1 comes into a world that has just opened.
 */
public final class HostRelay {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static @Nullable HostRelay running;

	private final IntegratedServer server;
	private final UUID leaving;
	private final GameProfile heir;
	/** Whether the server has seen both of them out and has its new owner. Null when it has to be asked. */
	private @Nullable CompletableFuture<Boolean> handedOver;
	private @Nullable Connection connection;

	private HostRelay(final IntegratedServer server, final UUID leaving, final GameProfile heir) {
		this.server = server;
		this.leaving = leaving;
		this.heir = heir;
	}

	public static boolean isRunning() {
		return running != null;
	}

	/** Who would go on if P1 left: the first of the guests who are in the world. */
	public static Optional<PlayerContext> heir() {
		return Couch.contexts().stream().filter(player -> !player.primary && player.isInWorld()).findFirst();
	}

	public static void request(final PlayerContext heir) {
		Guests.request(() -> start(Minecraft.getInstance(), heir));
	}

	/** Runs in the resting state. By then either of them can have left. */
	private static void start(final Minecraft minecraft, final PlayerContext heir) {
		IntegratedServer server = minecraft.getSingleplayerServer();
		ClientPacketListener listener = minecraft.getConnection();
		if (isRunning() || server == null || listener == null || !heir.isInWorld()) {
			return;
		}

		PlayerContext host = Couch.primary();
		Profile profile = heir.profile();
		Gamepad pad = heir.pad;
		LOGGER.info("[Couchcraft] {} leaves, and {} goes on as P1", host.name(), profile.name());
		running = new HostRelay(server, host.profile().id(), profile.gameProfile());

		// Without an owner, nobody stops the server by leaving.
		server.executeBlocking(() -> server.setSingleplayerProfile(null));
		Guests.remove(minecraft, heir);
		ScreenLayout.update(minecraft);
		Guests.abandon(listener.getConnection());
		listener.getConnection().disconnect(Component.translatable("couchcraft.join.left"));
		listener.close();
		minecraft.clearClientLevel(new GenericMessageScreen(Component.translatable("couchcraft.leave.handing_over", profile.name())));

		if (pad != null) {
			PadOwners.attach(host, pad);
		}

		HostSeat.give(minecraft, profile);
	}

	/** Runs in the resting state. */
	static void update(final Minecraft minecraft) {
		if (running != null) {
			running.advance(minecraft);
		}
	}

	/** The world has closed. */
	static void cancel() {
		running = null;
	}

	private void advance(final Minecraft minecraft) {
		if (this.connection == null) {
			this.comeIn(minecraft);
		} else if (minecraft.player != null) {
			LOGGER.info("[Couchcraft] {} has P1's place", Couch.primary().name());
			running = null;
		} else if (!this.connection.isConnected()) {
			LOGGER.warn("[Couchcraft] {} could not come back in, so the world closes", Couch.primary().name());
			HostSeat.closeWorld(minecraft);
		}
	}

	/** Once the server is ready, and one at a time: see {@link Guests#nextIn}. */
	private void comeIn(final Minecraft minecraft) {
		if (this.handedOver == null) {
			this.handedOver = this.server.submit(this::handOver);
		} else if (this.handedOver.isDone() && !this.handedOver.join()) {
			this.handedOver = null;
		} else if (this.handedOver.isDone() && Couch.contexts().stream().noneMatch(player -> player.stage() == GuestStage.CONNECTING)) {
			this.connection = LocalConnector.connect(minecraft, Couch.primary());
		}
	}

	/** On the server's thread. Someone who is still in would be thrown out, or keep the new one from coming in. */
	private boolean handOver() {
		PlayerList players = this.server.getPlayerList();
		if (players.getPlayer(this.leaving) != null || players.getPlayer(this.heir.id()) != null) {
			return false;
		}

		this.server.setSingleplayerProfile(this.heir);
		return true;
	}
}
