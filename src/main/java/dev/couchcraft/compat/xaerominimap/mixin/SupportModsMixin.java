package dev.couchcraft.compat.xaerominimap.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With Xaero's World Map installed, the minimap shows what that one has mapped. That is what P1 sees, also in P1's dimension, so the
 * minimap of a guest goes on mapping by itself.
 */
@Mixin(targets = "xaero.common.mods.SupportMods")
public abstract class SupportModsMixin {
	@ModifyReturnValue(method = {"shouldUseWorldMapChunks", "shouldUseWorldMapCaveChunks"}, at = @At("RETURN"))
	private boolean couchcraft$onlyForP1(final boolean uses) {
		return uses && !Couch.isGuestActive();
	}
}
