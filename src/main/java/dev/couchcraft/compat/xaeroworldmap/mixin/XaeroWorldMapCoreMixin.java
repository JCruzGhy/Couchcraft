package dev.couchcraft.compat.xaeroworldmap.mixin;

import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Xaero's World Map locks the files of the map of a world, so only one session can use it. A guest's login closed P1's to open another,
 * which never got the files. Without one of their own, guests see the map of P1.
 */
@Mixin(targets = "xaero.map.core.XaeroWorldMapCore")
public abstract class XaeroWorldMapCoreMixin {
	@Inject(method = "onPlayNetHandler", at = @At("HEAD"), cancellable = true)
	private static void couchcraft$hostOnly(final CallbackInfo ci) {
		if (Couch.isGuestActive()) {
			ci.cancel();
		}
	}
}
