package dev.couchcraft.compat.horseman.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Horseman goes from the inventory of the horse to that of the player, and leaves the mouse where it was. A guest has no mouse: it was P1's
 * that moved.
 */
@Mixin(targets = "io.github.mortuusars.horseman.client.SwitchInventory")
public abstract class SwitchInventoryMixin {
	@WrapWithCondition(
		method = {"lambda$switchToInventory$0", "restoreMousePosIfNeeded"},
		at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLMouse;SDL_WarpMouseInWindow(JFF)V"),
		require = 2
	)
	private static boolean couchcraft$onlyP1HasAMouse(final long window, final float x, final float y) {
		return !Couch.isGuestActive();
	}
}
