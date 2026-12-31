package dev.couchcraft.compat.pingwheel.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * With its key on the same button as picking blocks, Ping Wheel looks only at the one of picking, and at nothing within reach. Whoever chooses
 * its key on the wheel presses that one alone, and wants to point at whatever they look at.
 */
@Mixin(targets = "nx.pingwheel.common.util.InputUtils")
public abstract class InputUtilsMixin {
	@Shadow
	@Final
	public static KeyMapping KEY_BINDING_PING;

	@ModifyReturnValue(method = "consumePingHotkey", at = @At("RETURN"))
	private static boolean couchcraft$fromTheWheel(final boolean pressed) {
		PlayerContext player = Couch.current();
		// Asked first: a press that Ping Wheel has seen must not count again in the next tick.
		return player != null && player.controller.wheel().take(KEY_BINDING_PING) || pressed;
	}
}
