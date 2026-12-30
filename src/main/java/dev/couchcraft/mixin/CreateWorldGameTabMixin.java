package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.couchcraft.context.HostSeat;
import dev.couchcraft.gui.SharedWorldButton;
import net.minecraft.client.gui.layouts.GridLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds "Shared world" to the first tab of a new world, below its name, game mode, difficulty and commands. */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public abstract class CreateWorldGameTabMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void couchcraft$addSharedWorld(final CallbackInfo ci, @Local final GridLayout.RowHelper helper) {
		// The one before may have been left without creating it.
		HostSeat.forget();
		helper.addChild(SharedWorldButton.create(HostSeat.sharesNew(), 210, (button, shared) -> HostSeat.shareNew(shared)));
	}
}
