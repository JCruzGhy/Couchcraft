package dev.couchcraft.compat.entity_model_features.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;

/**
 * The parts of a body move with all of it. The arm in first person is one of them, but there is no body there: when somebody floated and
 * their body leaned, their arm came loose and swung around on their screen. It happens with one player too.
 */
@Mixin(value = EMFModelPartVanilla.class, remap = false)
public abstract class EMFModelPartVanillaMixin {
	@WrapWithCondition(
		method = "translateAndRotateNormally",
		at = @At(value = "INVOKE", target = "Ltraben/entity_model_features/models/parts/EMFModelPartRoot;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V")
	)
	private boolean couchcraft$withTheBody(final EMFModelPartRoot body, final PoseStack pose) {
		EMFEntityRenderState state = EMFState.state();
		return state == null || !state.isFirstPersonHand();
	}
}
