package dev.couchcraft.compat.xaerominimap.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.compat.xaerominimap.OthersOnTheMinimap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** It is asked for before anything is drawn on the map. */
@Mixin(targets = "xaero.common.minimap.render.MinimapRenderer")
public abstract class MinimapRendererMixin {
	@ModifyReturnValue(method = "getRenderAngle", at = @At("RETURN"))
	private double couchcraft$rememberAngle(final double degrees) {
		OthersOnTheMinimap.turnedBy(degrees);
		return degrees;
	}
}
