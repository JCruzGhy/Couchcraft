package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.gui.PadSignScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	/** Everyone shares Minecraft's options, but a player can choose this for themselves. */
	@ModifyExpressionValue(
		method = "sendPosition",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;")
	)
	private Object couchcraft$ownAutoJump(final Object autoJump) {
		PlayerContext player = Couch.current();
		return player == null ? autoJump : player.controls().autoJump((Boolean)autoJump);
	}

	/** A sign placed with a controller is written with it too. */
	@Inject(method = "openTextEdit", at = @At("HEAD"), cancellable = true)
	private void couchcraft$writeWithController(final SignBlockEntity sign, final SignTextSlot slot, final CallbackInfo ci) {
		PlayerContext player = Couch.current();
		if (player != null && player.controller.isInUse()) {
			Minecraft minecraft = Minecraft.getInstance();
			minecraft.gui.setScreen(new PadSignScreen(sign, slot, minecraft.isTextFilteringEnabled()));
			ci.cancel();
		}
	}
}
