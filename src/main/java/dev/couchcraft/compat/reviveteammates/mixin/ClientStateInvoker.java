package dev.couchcraft.compat.reviveteammates.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.herobrinecraft.revive.client.ClientState")
public interface ClientStateInvoker {
	@Invoker("isDowned")
	static boolean couchcraft$isDowned(final Player player) {
		throw new AssertionError();
	}
}
