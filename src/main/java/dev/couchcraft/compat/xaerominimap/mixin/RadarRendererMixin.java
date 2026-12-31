package dev.couchcraft.compat.xaerominimap.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.couchcraft.compat.xaerolib.mixin.XaeroBufferProviderInvoker;
import dev.couchcraft.compat.xaerominimap.OthersOnTheMinimap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** See {@link OthersOnTheMinimap}. */
@Mixin(targets = "xaero.hud.minimap.radar.render.element.RadarRenderer")
public abstract class RadarRendererMixin {
	/** From the middle of the arrow to its edge, for the name that goes below. */
	private static final float HALF = 5.0F;

	@Inject(method = "renderDot", at = @At("HEAD"), cancellable = true)
	private void couchcraft$arrowInstead(
		final Entity entity,
		final Player player,
		final boolean smooth,
		final float optionalScale,
		final double height,
		final float dotScale,
		final boolean cave,
		final PoseStack pose,
		final @Coerce Object buffers,
		final CallbackInfoReturnable<Float> cir
	) {
		if (OthersOnTheMinimap.draw(entity, pose, (XaeroBufferProviderInvoker)buffers)) {
			cir.setReturnValue(HALF);
		}
	}
}
