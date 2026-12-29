package dev.couchcraft.mixin;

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

/** A sign placed with a controller is written with it too. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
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
