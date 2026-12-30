package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.platform.InputConstants;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Who asks whether a key is down means the one of the player who is live. The keyboard is P1's, and a controller counts as one. */
@Mixin(InputConstants.class)
public abstract class InputConstantsMixin {
	@ModifyReturnValue(method = "isKeyDown", at = @At("RETURN"))
	private static boolean couchcraft$ofThisPlayer(final boolean down, final int key) {
		PlayerContext player = Couch.current();
		return player == null ? down : down && player.primary || player.pad != null && player.controller.isHolding(key);
	}
}
