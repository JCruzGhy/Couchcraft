package dev.couchcraft.compat.sereneseasons.mixin;

import dev.couchcraft.compat.sereneseasons.SeasonalWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** It counts the days of each dimension on its own between what the server says, and with two players there they went by twice as fast. */
@Mixin(targets = "sereneseasons.season.SeasonHandlerClient")
public abstract class SeasonHandlerClientMixin {
	@Inject(method = "onClientTick", at = @At("HEAD"), cancellable = true)
	private static void couchcraft$oncePerDimension(final CallbackInfo ci) {
		SeasonalWorld.update();
		if (SeasonalWorld.hasTicked()) {
			ci.cancel();
		}
	}
}
