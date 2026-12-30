package dev.couchcraft.compat.create.mixin;

import dev.couchcraft.compat.NotFinal;
import org.spongepowered.asm.mixin.Mixin;

/** See {@code CreateState}: what these keep in constants is replaced by that of each player. */
@NotFinal
@Mixin(targets = {
	"com.simibubi.create.content.trains.CameraDistanceModifier",
	"com.simibubi.create.foundation.utility.CameraAngleAnimationService",
	"net.createmod.catnip.ghostblock.GhostBlocks",
	"net.createmod.catnip.gui.ScreenOpener",
	"net.createmod.catnip.outliner.Outliner"
})
public abstract class OneForEachPlayerMixin {
}
