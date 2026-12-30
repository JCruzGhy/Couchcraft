package dev.couchcraft.compat.distanthorizons.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.HostRelay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** What it takes for granted about the only player there is. */
@Mixin(ClientApi.class)
public abstract class ClientApiMixin {
	/**
	 * It works less while the camera moves fast, and measures that from one view to the next. With several players that is how far they are
	 * from each other.
	 */
	@ModifyReturnValue(method = "getAvgCameraSpeed", at = @At("RETURN"))
	private double couchcraft$notBetweenPlayers(final double speed) {
		return Couch.isSplit() ? 0.0 : speed;
	}

	/** It frees everything when a connection closes, as if the world did. Here it stays open for the others. */
	@Inject(method = "onClientOnlyDisconnected", at = @At("HEAD"), cancellable = true)
	private void couchcraft$worldStaysOpen(final CallbackInfo ci) {
		if (Couch.isGuestActive() || HostRelay.isRunning()) {
			ci.cancel();
		}
	}
}
