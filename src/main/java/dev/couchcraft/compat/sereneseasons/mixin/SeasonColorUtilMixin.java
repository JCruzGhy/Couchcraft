package dev.couchcraft.compat.sereneseasons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.compat.sereneseasons.SeasonalWorld;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** See {@link SeasonalWorld}. */
@Mixin(targets = "sereneseasons.util.SeasonColorUtil")
public abstract class SeasonColorUtilMixin {
	@WrapOperation(
		method = {"applySeasonalGrassColouring", "applySeasonalFoliageColouring"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;dimension()Lnet/minecraft/resources/ResourceKey;"),
		require = 2
	)
	private static ResourceKey<Level> couchcraft$whereTheSeasonsAre(final ClientLevel live, final Operation<ResourceKey<Level>> original) {
		Level seasonal = SeasonalWorld.current();
		return seasonal == null ? original.call(live) : seasonal.dimension();
	}
}
