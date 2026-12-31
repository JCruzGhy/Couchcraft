package dev.couchcraft.compat.reviveteammates.mixin;

import dev.couchcraft.compat.NotFinal;
import org.spongepowered.asm.mixin.Mixin;

/** See {@code SharedState}: who is down is a constant, and here each player has their own. */
@NotFinal
@Mixin(targets = "net.herobrinecraft.revive.client.ClientState")
public abstract class OneForEachPlayerMixin {
}
