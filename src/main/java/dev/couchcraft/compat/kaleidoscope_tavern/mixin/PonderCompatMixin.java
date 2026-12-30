package dev.couchcraft.compat.kaleidoscope_tavern.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Kaleidoscope Tavern explains its blocks inside Create, if there is a mod called like that. It means Create Fly: Create Beta has the same
 * name and other classes, and the game didn't open with both. Without those classes, there is no explaining.
 */
@Mixin(targets = "com.github.ysbbbbbb.kaleidoscopetavern.compat.create.ponder.init.PonderCompat")
public abstract class PonderCompatMixin {
	@Inject(method = "init", at = @At("HEAD"), cancellable = true)
	private static void couchcraft$onlyWithCreateFly(final CallbackInfo ci) {
		if (PonderCompatMixin.class.getClassLoader().getResource("com/zurrtum/create/client/ponder/api/registration/PonderPlugin.class") == null) {
			ci.cancel();
		}
	}
}
