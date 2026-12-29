package dev.couchcraft.compat.distanthorizons.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.seibel.distanthorizons.common.wrappers.block.AbstractDhTintGetter;
import dev.couchcraft.compat.distanthorizons.PlayerHorizons;
import net.minecraft.client.multiplayer.ClientLevel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Its threads look for the color of a biome in the live player's world, and a guest who is coming in hasn't got one. A block whose color
 * fails once is left without it until the game closes: all the grass far away could turn grey, for everyone.
 */
@Mixin(AbstractDhTintGetter.class)
public abstract class AbstractDhTintGetterMixin {
	@ModifyExpressionValue(
		method = "lambda$getClientBiome$0",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;level:Lnet/minecraft/client/multiplayer/ClientLevel;")
	)
	private static @Nullable ClientLevel couchcraft$worldOfP1(final @Nullable ClientLevel live) {
		return live != null ? live : PlayerHorizons.worldOfP1();
	}
}
