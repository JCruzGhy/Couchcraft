package dev.couchcraft.compat.sereneseasons.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.compat.sereneseasons.SeasonalWorld;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The leaves of the birches, which have a color of their own. See {@link SeasonalWorld}. */
@Mixin(targets = "sereneseasons.init.ModClient$1")
public abstract class BirchColorMixin {
	@WrapOperation(
		method = "colorInWorld",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;level()Lnet/minecraft/world/level/Level;")
	)
	private Level couchcraft$whereTheSeasonsAre(final @Nullable LocalPlayer live, final Operation<Level> original) {
		Level seasonal = SeasonalWorld.current();
		return seasonal == null ? original.call(live) : seasonal;
	}
}
