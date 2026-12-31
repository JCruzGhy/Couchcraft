package dev.couchcraft.compat.entity_model_features;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

/**
 * To save time, Entity Model Features leaves far creatures in the last pose it worked out for them, which it keeps by their UUID. A player is
 * drawn in very different ways at once: all of them in the view of the other, and only their arm in their own. Sharing one pose, P2's arm could take
 * that of the body that P1 is looking at, and the other way around.
 */
public final class PoseOfEachView {
	private static final long FIRST_PERSON = 1L << 32;

	private PoseOfEachView() {
	}

	/** What to keep the pose by. Creatures look the same to everybody, and go on sharing theirs. */
	public static UUID key(final UUID uuid, final EMFEntityRenderState creature) {
		PlayerContext viewer = Couch.current();
		return viewer != null && creature.emfEntity() instanceof Player ? key(uuid, viewer.slot, creature.isFirstPersonHand()) : uuid;
	}

	/** @param arm whether it is the arm that its owner sees */
	static UUID key(final UUID uuid, final int viewer, final boolean arm) {
		return new UUID(uuid.getMostSignificantBits(), uuid.getLeastSignificantBits() ^ (viewer + 1L) ^ (arm ? FIRST_PERSON : 0L));
	}
}
