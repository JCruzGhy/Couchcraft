package dev.couchcraft.compat.distanthorizons;

import com.mojang.logging.LogUtils;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import dev.couchcraft.compat.Compat;
import dev.couchcraft.compat.ContextCompat;
import dev.couchcraft.context.PlayerContext;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import org.slf4j.Logger;

/**
 * Distant Horizons keeps the far terrain of each dimension in one tree, centered on whoever is live when its timer looks. Two players
 * far from each other kept pulling it from one to the other. So each guest gets trees of their own: see {@link PlayerHorizons}.
 * <p>
 * It also remembers the world it last drew, and takes the light for the next view before changing it: a player in the End left theirs
 * for the Overworld. So each player has their own, which can be null until something is drawn.
 */
public final class DistantHorizonsCompat implements ContextCompat {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** The timer reads them from a thread of its own. */
	private static final Set<PlayerContext> GUESTS = new CopyOnWriteArraySet<>();
	private static final Map<PlayerContext, IClientLevelWrapper> LAST_DRAWN = new IdentityHashMap<>();

	private DistantHorizonsCompat() {
	}

	/** Only called when Distant Horizons is installed. */
	public static void register() {
		Compat.register(new DistantHorizonsCompat());
		LOGGER.info("[Couchcraft] Distant Horizons found: every player gets their own horizon");
	}

	static Set<PlayerContext> guests() {
		return GUESTS;
	}

	@Override
	public void create(final PlayerContext context) {
		GUESTS.add(context);
	}

	@Override
	public void save(final PlayerContext context) {
		LAST_DRAWN.put(context, ClientApi.RENDER_STATE.clientLevelWrapper);
	}

	@Override
	public void load(final PlayerContext context) {
		ClientApi.RENDER_STATE.clientLevelWrapper = LAST_DRAWN.get(context);
	}

	/** Their trees go the next time the timer looks. */
	@Override
	public void destroy(final PlayerContext context) {
		GUESTS.remove(context);
		LAST_DRAWN.remove(context);
	}
}
