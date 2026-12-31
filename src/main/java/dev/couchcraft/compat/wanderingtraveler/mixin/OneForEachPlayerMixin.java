package dev.couchcraft.compat.wanderingtraveler.mixin;

import dev.couchcraft.compat.NotFinal;
import org.spongepowered.asm.mixin.Mixin;

/** See {@code SharedState}: the titles that have been shown are in constants, and here each player has their own. */
@NotFinal
@Mixin(targets = {"com.chillpavz.wanderingtraveler.title.TitleState", "com.chillpavz.wanderingtraveler.title.TitleTracker"})
public abstract class OneForEachPlayerMixin {
}
