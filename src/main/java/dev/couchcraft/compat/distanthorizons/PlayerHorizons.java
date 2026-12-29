package dev.couchcraft.compat.distanthorizons;

import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper;
import com.seibel.distanthorizons.core.file.fullDatafile.GeneratedFullDataSourceProvider;
import com.seibel.distanthorizons.core.level.ClientLevelModule;
import com.seibel.distanthorizons.core.level.DhClientServerLevel;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.render.RenderBufferHandler;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The far terrain that each player sees in one dimension. P1 has the tree of Distant Horizons, and the guests who are there get one each.
 * It is moved on by the mod's timer, on its thread, where the live player can change at any moment: where everyone is comes from
 * their own camera.
 */
public final class PlayerHorizons {
	/** Whose tree is being moved, on the thread of the timer. */
	private static @Nullable PlayerContext moving;

	private final DhClientServerLevel dimension;
	private final Map<PlayerContext, ClientLevelModule> guests = new ConcurrentHashMap<>();
	private int turn;

	public PlayerHorizons(final DhClientServerLevel dimension) {
		this.dimension = dimension;
	}

	/**
	 * @param first P1's tree
	 * @return whether there was more than one player to think of
	 */
	public boolean tick(final ClientLevelModule first) {
		List<PlayerContext> here = new ArrayList<>(this.playersHere());
		List.copyOf(this.guests.keySet()).stream().filter(guest -> !here.contains(guest)).forEach(guest -> this.guests.remove(guest).close());
		if (DistantHorizonsCompat.guests().isEmpty()) {
			return false;
		}

		if (!here.contains(Couch.primary()) && first.isRendering()) {
			first.stopRenderer();
		}

		// The one who goes first takes all the room there is for loading.
		Collections.rotate(here, this.turn++);
		here.forEach(player -> move(player, player.primary ? first : this.guests.computeIfAbsent(player, guest -> new ClientLevelModule(this.dimension))));
		return true;
	}

	private static void move(final PlayerContext player, final ClientLevelModule tree) {
		if (!tree.isRendering()) {
			tree.startRenderer();
		}

		moving = player;
		try {
			tree.clientTick();
		} finally {
			moving = null;
		}
	}

	/** @param live where the live player is */
	public static DhBlockPos2D center(final DhBlockPos2D live) {
		if (moving == null) {
			return live;
		}

		Vec3 camera = moving.gameRenderer.mainCamera().position();
		return new DhBlockPos2D((int)camera.x, (int)camera.z);
	}

	/** In the queue for generating terrain. */
	public static int placesForEach() {
		return GeneratedFullDataSourceProvider.getMaxRetrievalQueueCount() / (DistantHorizonsCompat.guests().size() + 1);
	}

	private List<PlayerContext> playersHere() {
		return Stream.concat(Stream.of(Couch.primary()), DistantHorizonsCompat.guests().stream()).filter(this::isHere).toList();
	}

	private boolean isHere(final PlayerContext player) {
		ClientLevel world = worldOf(player);
		return world != null && ClientLevelWrapper.getWrapper(world).getDhLevel() == this.dimension;
	}

	private static @Nullable ClientLevel worldOf(final PlayerContext player) {
		Entity entity = player.gameRenderer.mainCamera().entity();
		return entity != null && entity.level() instanceof ClientLevel level ? level : null;
	}

	/** For whoever needs one, no matter which. */
	public static @Nullable ClientLevel worldOfP1() {
		return worldOf(Couch.primary());
	}

	/** The world of any player who is here, or {@code live} if nobody is. */
	public @Nullable IClientLevelWrapper world(final @Nullable IClientLevelWrapper live) {
		return this.playersHere().stream().findFirst().map(PlayerHorizons::worldOf).map(ClientLevelWrapper::getWrapper).orElse(live);
	}

	/** Null until their tree has started. */
	public @Nullable RenderBufferHandler buffersFor(final PlayerContext guest) {
		ClientLevelModule tree = this.guests.get(guest);
		ClientLevelModule.ClientRenderState state = tree == null ? null : tree.ClientRenderStateRef.get();
		return state == null ? null : state.renderBufferHandler;
	}

	public void forEachGuest(final Consumer<ClientLevelModule> action) {
		this.guests.values().forEach(action);
	}

	public void close() {
		this.forEachGuest(ClientLevelModule::close);
		this.guests.clear();
	}
}
