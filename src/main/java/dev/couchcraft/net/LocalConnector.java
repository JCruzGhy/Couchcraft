package dev.couchcraft.net;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.mixin.access.MinecraftAccessor;
import java.net.SocketAddress;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.Connection;
import net.minecraft.network.ServerConnectionDetails;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;

/**
 * Logs a player into the integrated server over an in-process memory channel, exactly the way vanilla
 * logs in the host when a world opens. Memory connections skip authentication, so the server creates an offline profile from the name.
 */
public final class LocalConnector {
	private static final Map<IntegratedServer, SocketAddress> MEMORY_ADDRESSES = new WeakHashMap<>();

	private LocalConnector() {
	}

	public static Connection connect(final Minecraft minecraft, final PlayerContext player) {
		IntegratedServer server = minecraft.getSingleplayerServer();
		if (server == null) {
			throw new IllegalStateException("There is no world to join");
		}

		SocketAddress address = MEMORY_ADDRESSES.computeIfAbsent(server, s -> s.getConnection().startMemoryChannel());
		Connection connection = Connection.connectToLocalServer(address);
		try (Couch.Scope ignored = Couch.enter(player)) {
			ClientHandshakePacketListenerImpl listener = new ClientHandshakePacketListenerImpl(
				connection, minecraft, null, null, false, null, status -> {}, new LevelLoadTracker(), null
			);
			connection.initiateServerboundPlayConnection(ServerConnectionDetails.local(address), listener);
			connection.send(new ServerboundHelloPacket(player.name(), player.profile().id()));
			// Vanilla ticks a connection that is still logging in through Minecraft.pendingConnection.
			((MinecraftAccessor)minecraft).couchcraft$setPendingConnection(connection);
		}

		return connection;
	}
}
