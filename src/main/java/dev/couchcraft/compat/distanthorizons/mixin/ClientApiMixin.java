package dev.couchcraft.compat.distanthorizons.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * It works less while the camera moves fast, and measures that from one view to the next. With several players that is how far they are
 * from each other.
 */
@Mixin(ClientApi.class)
public abstract class ClientApiMixin {
	@ModifyReturnValue(method = "getAvgCameraSpeed", at = @At("RETURN"))
	private double couchcraft$notBetweenPlayers(final double speed) {
		return Couch.isSplit() ? 0.0 : speed;
	}
}
