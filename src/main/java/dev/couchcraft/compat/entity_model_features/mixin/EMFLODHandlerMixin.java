package dev.couchcraft.compat.entity_model_features.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.compat.entity_model_features.PoseOfEachView;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.utils.EMFLODHandler;

/** How many frames each creature has left in its last pose. See {@link PoseOfEachView}. */
@Mixin(value = EMFLODHandler.class, remap = false)
public abstract class EMFLODHandlerMixin {
	@WrapOperation(
		method = "isLODSkippingThisFrame",
		at = @At(value = "INVOKE", target = "Ltraben/entity_model_features/models/animation/state/EMFEntityRenderState;uuid()Ljava/util/UUID;")
	)
	private static UUID couchcraft$ofThisView(final EMFEntityRenderState creature, final Operation<UUID> original) {
		return PoseOfEachView.key(original.call(creature), creature);
	}
}
