package dev.couchcraft.mixin;

import dev.couchcraft.input.Rumble;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
	@Inject(method = "destroyBlock", at = @At("RETURN"))
	private void couchcraft$feelTheBlockBreak(final BlockPos pos, final CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue()) {
			Rumble.onBlockBroken();
		}
	}
}
