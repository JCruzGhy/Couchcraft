package dev.couchcraft.compat.xaerominimap.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.couchcraft.compat.xaerominimap.KeysOfEach;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** See {@link KeysOfEach}. */
@Mixin(targets = "xaero.hud.controls.key.KeyMappingController")
public abstract class KeyMappingControllerMixin {
	@Unique
	private final KeysOfEach couchcraft$keys = new KeysOfEach();

	@WrapMethod(method = "isPressed")
	private boolean couchcraft$byThisPlayer(final Operation<Boolean> original) {
		return Couch.ready() ? this.couchcraft$keys.isPressed() : original.call();
	}

	@WrapMethod(method = "setPressed")
	private void couchcraft$byThisPlayer(final boolean pressed, final Operation<Void> original) {
		original.call(pressed);
		if (Couch.ready()) {
			this.couchcraft$keys.setPressed(pressed);
		}
	}
}
