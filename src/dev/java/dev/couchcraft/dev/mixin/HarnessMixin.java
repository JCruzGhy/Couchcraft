package dev.couchcraft.dev.mixin;

import dev.couchcraft.dev.Capture;
import dev.couchcraft.dev.Harness;
import dev.couchcraft.dev.Noise;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class HarnessMixin {
	@Inject(method = "runTick", at = @At("HEAD"))
	private void couchcraft$runScript(final boolean advanceGameTime, final CallbackInfo ci) {
		Harness.frame((Minecraft)(Object)this);
	}

	@Inject(method = "stop", at = @At("HEAD"))
	private void couchcraft$checkClosing(final CallbackInfo ci) {
		Harness.onClosing((Minecraft)(Object)this);
	}

	/** Couchcraft wraps this same call to draw every player and put the views together, so everything is ready after it. */
	@Inject(
		method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render()V", shift = At.Shift.AFTER)
	)
	private void couchcraft$capture(final boolean advanceGameTime, final CallbackInfo ci) {
		Capture.takePending((Minecraft)(Object)this);
		Noise.look();
	}
}
