package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.render.FieldOfView;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Everyone shares Minecraft's options, but a player can have their own field of view. See {@link FieldOfView}. */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@ModifyExpressionValue(
		method = {"createCullFrustum", "calculateFov", "getMaxZoom", "calculateFogType"},
		at = @At(value = "INVOKE", target = "Ljava/lang/Integer;intValue()I"),
		require = 4
	)
	private int couchcraft$ownFov(final int fov) {
		PlayerContext player = Couch.current();
		return player == null ? fov : FieldOfView.of(player, fov);
	}
}
