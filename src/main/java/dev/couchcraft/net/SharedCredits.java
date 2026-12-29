package dev.couchcraft.net;

import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerPlayer;

/** The couch beats the dragon together, so whoever is in the End sees the credits together. Runs on the server thread. */
public final class SharedCredits {
	private SharedCredits() {
	}

	/** Called when {@code leaving} has just left the End for the credits. Like them, the others see the credits only once. */
	public static void show(final ServerPlayer leaving) {
		if (!isOnCouch(leaving)) {
			return;
		}

		for (ServerPlayer player : leaving.level().players()) {
			if (isOnCouch(player) && !player.seenCredits) {
				// Only the packet. Without vanilla's wonGame, closing the credits leaves the player where they were.
				player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0F));
				player.seenCredits = true;
			}
		}
	}

	/** The host and the guests, but not whoever joined over LAN. */
	private static boolean isOnCouch(final ServerPlayer player) {
		return GuestLogins.contains(player.getUUID()) || player.level().getServer().isSingleplayerOwner(player.nameAndId());
	}
}
