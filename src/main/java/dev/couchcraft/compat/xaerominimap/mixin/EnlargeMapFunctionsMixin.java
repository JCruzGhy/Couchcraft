package dev.couchcraft.compat.xaerominimap.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The minimap is large for as long as its key is down, unless the settings say that it changes with each press. With a controller nothing is held
 * down, so for whoever has one it always changes with each press.
 */
@Mixin(targets = {
	"xaero.hud.minimap.controls.key.function.HeldEnlargeMapFunction", "xaero.hud.minimap.controls.key.function.ToggledEnlargeMapFunction"
})
public abstract class EnlargeMapFunctionsMixin {
	@ModifyExpressionValue(method = {"onPress", "onRelease"}, at = @At(value = "INVOKE", target = "Ljava/lang/Boolean;booleanValue()Z"))
	private boolean couchcraft$withEachPress(final boolean toggled) {
		PlayerContext player = Couch.current();
		return toggled || player != null && player.pad != null;
	}
}
