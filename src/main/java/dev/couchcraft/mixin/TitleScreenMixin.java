package dev.couchcraft.mixin;

import dev.couchcraft.gui.ContinueButton;
import dev.couchcraft.gui.CursorHint;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds "Continue" above "Singleplayer", which is where a controller's cursor starts. */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen implements CursorHint {
	@Unique
	private @Nullable ContinueButton couchcraft$continueButton;

	protected TitleScreenMixin(final Component title) {
		super(title);
	}

	@Inject(method = "createNormalMenuOptions", at = @At("HEAD"))
	private void couchcraft$addContinue(final int topPos, final int spacing, final CallbackInfoReturnable<Integer> cir) {
		this.couchcraft$continueButton = this.addRenderableWidget(
			new ContinueButton(this.minecraft, this.width / 2 - 100, topPos - spacing, 200, 20)
		);
	}

	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.couchcraft$continueButton != null && this.couchcraft$continueButton.isUseful() ? this.couchcraft$continueButton : null;
	}
}
