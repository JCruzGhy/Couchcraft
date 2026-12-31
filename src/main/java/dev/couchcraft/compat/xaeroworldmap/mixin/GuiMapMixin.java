package dev.couchcraft.compat.xaeroworldmap.mixin;

import dev.couchcraft.compat.xaeroworldmap.OthersOnTheMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link OthersOnTheMap}. What the map is drawn on is a static, and each player has theirs: {@code SharedState}. */
@Mixin(targets = "xaero.map.gui.GuiMap")
public abstract class GuiMapMixin {
	@Shadow
	private double cameraX;

	@Shadow
	private double cameraZ;

	/** Pixels of the window for each block. */
	@Shadow
	private double scale;

	/** Pixels of the window for each one of the GUI. */
	@Shadow
	private double screenScale;

	@Shadow
	private ResourceKey<Level> lastNonNullViewedDimensionId;

	@Inject(method = "renderPreDropdown", at = @At("HEAD"))
	private void couchcraft$drawTheOthers(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
		OthersOnTheMap.draw(graphics, this.lastNonNullViewedDimensionId, this.cameraX, this.cameraZ, this.scale / this.screenScale);
	}
}
