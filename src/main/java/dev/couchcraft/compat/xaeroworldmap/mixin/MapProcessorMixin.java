package dev.couchcraft.compat.xaeroworldmap.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** With the map open the mod leaves the world undrawn, because it can't be seen. That is once for each frame, so with P1's open the others saw nothing new. */
@Mixin(targets = "xaero.map.MapProcessor")
public abstract class MapProcessorMixin {
	@ModifyReturnValue(method = "actuallySkippingWorldRender", at = @At("RETURN"))
	private boolean couchcraft$notForTheOthers(final boolean skips) {
		return skips && !Couch.isSplit();
	}
}
