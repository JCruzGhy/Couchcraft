package dev.couchcraft.compat.xaerominimap.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.couchcraft.context.Couch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Xaero's Minimap keeps one session per {@code ClientPacketListener} and finds the live one through the player's connection, so each
 * split-screen player could have their own minimap. But the login hook assumes a single connection: when a second one logs in while a
 * session is still open, it logs "Previous hud session still active" and closes that session, chunk textures included. A guest's
 * join closed the primary's session while the primary's connection still held it, and the primary's next minimap draw wrote into a
 * closed texture. With several players nobody's login closes the open session, also when P1's place changes hands; the cleanup in the same
 * method's failure path is untouched, and every session still closes with its own connection.
 */
@Mixin(targets = "xaero.common.core.XaeroMinimapCore")
public abstract class XaeroMinimapCoreMixin {
	@WrapWithCondition(
		method = "onPlayNetHandler",
		at = @At(value = "INVOKE", target = "Lxaero/common/core/XaeroMinimapCore;cleanupCurrentSession()V", ordinal = 0)
	)
	private static boolean couchcraft$keepOtherPlayersSession() {
		return !Couch.isSplit();
	}
}
