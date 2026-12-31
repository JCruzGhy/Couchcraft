package dev.couchcraft.compat.entity_model_features.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.compat.entity_model_features.PoseOfEachView;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.animation.math.asm.ASMAnimationHandler;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;

/** The last pose of each creature. See {@link PoseOfEachView}. */
@Mixin(value = ASMAnimationHandler.class, remap = false)
public abstract class ASMAnimationHandlerMixin {
	@WrapOperation(
		method = {"canLODPause", "animateInnerLOD", "animateInnerNoLOD"},
		at = @At(value = "INVOKE", target = "Ltraben/entity_model_features/models/animation/state/EMFEntityRenderState;uuid()Ljava/util/UUID;"),
		require = 3
	)
	private static UUID couchcraft$ofThisView(final EMFEntityRenderState creature, final Operation<UUID> original) {
		return PoseOfEachView.key(original.call(creature), creature);
	}
}
