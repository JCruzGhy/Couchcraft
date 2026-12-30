package dev.couchcraft.dev.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fabric API doesn't let mods register what entities send in Minecraft's own way, but only complains in a development client. Whoever
 * installs Sails and Airships has no problem, so here it has to open too.
 */
@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.object.builder.FabricEntityDataRegistryImpl")
public abstract class FabricEntityDataRegistryMixin {
	@ModifyReturnValue(method = "hasStoredVanillaHandlers", at = @At("RETURN"))
	private static boolean couchcraft$asInARealGame(final boolean stored) {
		return false;
	}
}
