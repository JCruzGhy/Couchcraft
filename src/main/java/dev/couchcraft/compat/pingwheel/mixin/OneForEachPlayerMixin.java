package dev.couchcraft.compat.pingwheel.mixin;

import dev.couchcraft.compat.NotFinal;
import org.spongepowered.asm.mixin.Mixin;

/** See {@code SharedState}: the list of what is being pointed at is a constant, and here each player has their own. */
@NotFinal
@Mixin(targets = "nx.pingwheel.common.core.PingManager")
public abstract class OneForEachPlayerMixin {
}
