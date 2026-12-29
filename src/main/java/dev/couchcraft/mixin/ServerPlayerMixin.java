package dev.couchcraft.mixin;

import dev.couchcraft.net.SharedCredits;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link SharedCredits}. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	@Inject(method = "showEndCredits", at = @At("TAIL"))
	private void couchcraft$creditsForTheCouch(final CallbackInfo ci) {
		SharedCredits.show((ServerPlayer)(Object)this);
	}
}
