package dev.couchcraft.compat.reviveteammates;

import dev.couchcraft.compat.reviveteammates.mixin.ClientStateInvoker;
import dev.couchcraft.input.PadAction;
import java.util.Optional;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;

/**
 * Whoever is down has thirty seconds, and no time for a menu. Two buttons that are of no use to them do what the mod has keys for. One of those
 * has to be held, which a menu can't do.
 */
public final class WhileDown {
	private WhileDown() {
	}

	/** What {@code action} does for that player, who is live, if they are down. */
	public static Optional<KeyMapping> keyFor(final PadAction action, final LocalPlayer player) {
		String key = switch (action) {
			case PICK -> "key.reviveteammates.pressure";
			case SWAP_HANDS -> "key.reviveteammates.give_up";
			default -> null;
		};
		return key != null && ClientStateInvoker.couchcraft$isDowned(player) ? Optional.ofNullable(KeyMapping.get(key)) : Optional.empty();
	}
}
