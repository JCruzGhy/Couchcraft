package dev.couchcraft.net;

import dev.couchcraft.context.HostSeat;
import dev.couchcraft.mixin.access.PrimaryLevelDataAccessor;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.storage.WorldData;
import org.jspecify.annotations.Nullable;

/**
 * Who a world says its owner is. Vanilla writes down whoever opened it last, and the next one to open it gets that player's things: it
 * takes for granted that they are the same person with another account.
 * <p>
 * Here several people open the same world, so only the Minecraft account counts as its owner, whoever is hosting and wherever the
 * account plays. A profile only ever has its own things, and the world can still be opened without Couchcraft.
 */
public final class SavedOwner {
	private SavedOwner() {
	}

	/** Whether that player gets the things of the last owner instead of those under their own ID. */
	public static boolean inherits(final UUID player) {
		return Minecraft.getInstance().isLocalPlayer(player);
	}

	/** What to write down as the owner while {@code host} is hosting. Null leaves the one there was. */
	public static @Nullable UUID toSave(final UUID host) {
		return HostSeat.isTakenByProfile() ? null : host;
	}

	/** Once what the account inherited is saved as its own, it has to find that the next time, and not what it inherited. */
	public static void onSaved(final WorldData world, final UUID player) {
		if (inherits(player) && world instanceof PrimaryLevelDataAccessor data) {
			data.couchcraft$setSinglePlayerUUID(player);
		}
	}
}
