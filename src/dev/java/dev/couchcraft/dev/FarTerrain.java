package dev.couchcraft.dev;

import com.seibel.distanthorizons.common.wrappers.block.ClientBlockStateColorCache;
import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper;
import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.render.QuadTree.LodRenderSection;
import com.seibel.distanthorizons.core.render.RenderBufferHandler;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Set;

/** What Distant Horizons has ready, for {@link ModsHorizon}. Only loaded when it is installed. */
final class FarTerrain {
	private FarTerrain() {
	}

	/** How much of the square around a player already has something to see. All of it is a bit over 1. */
	static double ready(final int slot) {
		double[] ready = new double[1];
		Players.as(slot, minecraft -> {
			IDhLevel world = ClientLevelWrapper.getWrapper(minecraft.level).getDhLevel();
			RenderBufferHandler buffers = world == null ? null : world.getRenderBufferHandler();
			if (buffers != null) {
				ArrayList<LodRenderSection> pieces = new ArrayList<>();
				buffers.lodQuadTree.populateListWithEnabledRenderSections(pieces);
				double area = pieces.stream()
					.filter(piece -> piece.renderBufferContainer != null && piece.renderBufferContainer.vboBufferCount() > 0)
					.mapToDouble(piece -> Math.pow(DhSectionPos.getBlockWidth(piece.pos), 2.0)).sum();
				ready[0] = area / Math.pow(buffers.lodQuadTree.blockRenderDistanceDiameter, 2.0);
			}
		});
		return ready[0];
	}

	/** The blocks it couldn't get the color of. They stay grey until the game closes. */
	static Set<?> withoutColor() {
		try {
			Field field = ClientBlockStateColorCache.class.getDeclaredField("BROKEN_BLOCK_STATES");
			field.setAccessible(true);
			return (Set<?>)field.get(null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Distant Horizons has changed", e);
		}
	}
}
