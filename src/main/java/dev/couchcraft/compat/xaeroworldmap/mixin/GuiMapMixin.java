package dev.couchcraft.compat.xaeroworldmap.mixin;

import dev.couchcraft.compat.xaeroworldmap.OthersOnTheMap;
import dev.couchcraft.gui.MovingMap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** See {@link OthersOnTheMap} and {@link MovingMap}. What the map is drawn on is a static, and each player has theirs: {@code SharedState}. */
@Mixin(targets = "xaero.map.gui.GuiMap")
public abstract class GuiMapMixin implements MovingMap {
	@Unique
	private boolean couchcraft$menuOpen;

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

	@Override
	public void couchcraft$look(final double right, final double down) {
		this.cameraX += right * this.screenScale / this.scale;
		this.cameraZ += down * this.screenScale / this.scale;
	}

	@Override
	public boolean couchcraft$hasMenuOpen() {
		return this.couchcraft$menuOpen;
	}

	@Inject(method = "onDropdownOpen", at = @At("HEAD"))
	private void couchcraft$menuOpens(final CallbackInfo ci) {
		this.couchcraft$menuOpen = true;
	}

	@Inject(method = "onDropdownClosed", at = @At("HEAD"))
	private void couchcraft$menuCloses(final CallbackInfo ci) {
		this.couchcraft$menuOpen = false;
	}
}
