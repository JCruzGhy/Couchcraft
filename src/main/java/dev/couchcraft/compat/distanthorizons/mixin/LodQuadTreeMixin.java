package dev.couchcraft.compat.distanthorizons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.seibel.distanthorizons.core.render.QuadTree.LodQuadTree;
import dev.couchcraft.compat.distanthorizons.PlayerHorizons;
import java.util.Set;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** All trees ask for new terrain in the same queue, which has few places. The first one took each as soon as it was free. */
@Mixin(LodQuadTree.class)
public abstract class LodQuadTreeMixin {
	@Shadow
	@Final
	private Set<Long> queuedGenerationPosSet;

	@ModifyExpressionValue(
		method = "startQueuedRetrievalTasks",
		at = @At(value = "INVOKE", target = "Lcom/seibel/distanthorizons/core/file/fullDatafile/V2/FullDataSourceProviderV2;canQueueRetrievalNow()Z")
	)
	private boolean couchcraft$leavePlacesForTheOthers(final boolean hasPlaces) {
		return hasPlaces && this.queuedGenerationPosSet.size() < PlayerHorizons.placesForEach();
	}
}
