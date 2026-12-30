package dev.couchcraft.compat.presencefootsteps;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Presence Footsteps makes the steps of everybody around the player itself, so with several players together each step sounded once for each
 * of them, and never at the same moment. Here everyone makes their own, and those of a creature are for the first player who is near it.
 */
public final class StepsHeardOnce {
	/** How far the mod looks. */
	private static final double NEAR = 16.0;

	private StepsHeardOnce() {
	}

	public static boolean isForThisPlayer(final Entity walking) {
		PlayerContext current = Couch.current();
		if (!Couch.isSplit() || current.player() == walking) {
			return true;
		}

		return Couch.contexts().stream().noneMatch(other -> isOf(walking, other.player()) || other.slot < current.slot && isNear(walking, other.player()));
	}

	private static boolean isOf(final Entity walking, final LocalPlayer player) {
		return player != null && player.getUUID().equals(walking.getUUID());
	}

	private static boolean isNear(final Entity walking, final LocalPlayer player) {
		return player != null && player.level().dimension() == walking.level().dimension() && player.getBoundingBox().inflate(NEAR).intersects(walking.getBoundingBox());
	}
}
