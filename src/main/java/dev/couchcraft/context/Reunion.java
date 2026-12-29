package dev.couchcraft.context;

import com.mojang.logging.LogUtils;
import dev.couchcraft.config.CouchConfig;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Takes a couch player to another one, when they have lost each other. */
public final class Reunion {
	private static final Logger LOGGER = LogUtils.getLogger();

	private Reunion() {
	}

	/** Who {@code player} can go to. Nobody if it is turned off, or while they are dead. */
	public static List<PlayerContext> destinations(final PlayerContext player) {
		if (!CouchConfig.get().canGoToPlayers || !isAlive(player)) {
			return List.of();
		}

		return Couch.contexts().stream().filter(other -> other != player && isAlive(other)).toList();
	}

	private static boolean isAlive(final PlayerContext player) {
		return player.isInWorld() && player.player().isAlive();
	}

	public static void go(final Minecraft minecraft, final PlayerContext player, final PlayerContext destination) {
		IntegratedServer server = minecraft.getSingleplayerServer();
		if (server != null && destinations(player).contains(destination)) {
			UUID who = player.player().getUUID();
			UUID where = destination.player().getUUID();
			LOGGER.info("[Couchcraft] {} goes to {}", player.name(), destination.name());
			server.execute(() -> move(server.getPlayerList().getPlayer(who), server.getPlayerList().getPlayer(where)));
		}
	}

	/** On the server's thread. By then either of them can have left or died. */
	private static void move(final @Nullable ServerPlayer player, final @Nullable ServerPlayer destination) {
		if (player != null && destination != null && player.isAlive() && destination.isAlive()) {
			player.stopRiding();
			player.resetFallDistance();
			player.teleportTo(
				destination.level(), destination.getX(), destination.getY(), destination.getZ(), Set.of(), destination.getYRot(), destination.getXRot(), true
			);
		}
	}
}
