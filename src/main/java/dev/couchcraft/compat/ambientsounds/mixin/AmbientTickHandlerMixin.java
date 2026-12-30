package dev.couchcraft.compat.ambientsounds.mixin;

import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * AmbientSounds plays the wind, the birds and the sea of one place. Asked once per player, it went twice as fast, and with everyone in another
 * dimension it started again in every tick. There is one pair of speakers, so they are those of where P1 is, like the music.
 */
@Mixin(targets = "team.creative.ambientsounds.engine.AmbientTickHandler")
public abstract class AmbientTickHandlerMixin {
	@Inject(method = {"onTick", "loadLevel"}, at = @At("HEAD"), cancellable = true)
	private void couchcraft$whereP1Is(final CallbackInfo ci) {
		if (Couch.isGuestActive()) {
			ci.cancel();
		}
	}
}
