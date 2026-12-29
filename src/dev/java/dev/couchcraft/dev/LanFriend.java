package dev.couchcraft.dev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.util.Util;

/**
 * Another game on this computer ({@code -PcouchFriend}), which comes into the world of {@link LanSuite} as someone on the network
 * would, and closes with it.
 */
final class LanFriend {
	/** The name P2 has too. It is in {@code build.gradle} as well. */
	static final String NAME = "SameName";
	static final int PORT = 25599;

	/** Long enough for the other game to start and open its world. */
	private static final long TIMEOUT_MILLIS = 180_000L;

	private static final long STARTED = Util.getMillis();
	private static boolean connecting;
	private static boolean arrived;

	private LanFriend() {
	}

	static boolean isThisGame() {
		return Boolean.getBoolean("couchcraft.devFriend");
	}

	static void frame(final Minecraft minecraft) {
		boolean inWorld = minecraft.level != null;
		if (arrived && !inWorld) {
			System.exit(0);
		} else if (!arrived && Util.getMillis() - STARTED > TIMEOUT_MILLIS) {
			System.exit(1);
		}

		arrived |= inWorld;
		boolean refused = minecraft.gui.screen() instanceof DisconnectedScreen;
		if ((!connecting || refused) && minecraft.gui.overlay() == null && minecraft.gui.screen() != null) {
			connecting = true;
			String address = "127.0.0.1:" + PORT;
			ServerData server = new ServerData("Couchcraft", address, ServerData.Type.LAN);
			ConnectScreen.startConnecting(new TitleScreen(), minecraft, ServerAddress.parseString(address), server, false, null);
		}
	}
}
