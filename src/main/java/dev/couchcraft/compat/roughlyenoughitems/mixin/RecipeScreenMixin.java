package dev.couchcraft.compat.roughlyenoughitems.mixin;

import dev.couchcraft.gui.FreeCursor;
import dev.couchcraft.gui.Tabbed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** REI draws the ingredients and arrows itself, outside Minecraft's controller navigation. */
@Mixin(targets = "me.shedaniel.rei.impl.client.gui.screen.AbstractDisplayViewingScreen")
public abstract class RecipeScreenMixin implements FreeCursor, Tabbed {
	@Shadow
	public abstract void previousCategory();

	@Shadow
	public abstract void nextCategory();

	@Override
	public void changeTab(final int step) {
		if (step > 0) {
			this.nextCategory();
		} else {
			this.previousCategory();
		}
	}
}
