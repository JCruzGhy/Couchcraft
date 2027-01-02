package dev.couchcraft.compat.roughlyenoughitems.mixin;

import dev.couchcraft.compat.Compat;
import dev.couchcraft.compat.roughlyenoughitems.RecipeHistory;
import java.util.LinkedHashSet;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "me.shedaniel.rei.impl.client.REIRuntimeImpl")
public abstract class RecipeHistoryMixin implements RecipeHistory.Runtime {
	@Shadow
	private @Nullable Screen previousScreen;
	@Shadow
	private @Nullable AbstractContainerScreen<?> previousContainerScreen;
	@Shadow
	private LinkedHashSet<?> lastDisplayScreen;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void couchcraft$registerHistory(final CallbackInfo ci) {
		Compat.register(new RecipeHistory(this));
	}

	@Override
	public void couchcraft$savePages(final RecipeHistory.Pages pages) {
		pages.previous = this.previousScreen;
		pages.container = this.previousContainerScreen;
		pages.recipes = this.lastDisplayScreen;
	}

	@Override
	public void couchcraft$loadPages(final RecipeHistory.Pages pages) {
		this.previousScreen = pages.previous;
		this.previousContainerScreen = pages.container;
		this.lastDisplayScreen = pages.recipes;
	}
}
