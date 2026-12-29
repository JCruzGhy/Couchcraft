package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.HostRelay;
import dev.couchcraft.context.HostSeat;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.Reunion;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.gui.GoToScreen;
import dev.couchcraft.gui.LeaveWorldScreen;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds "Couch Co-op…" and "Go to…" to the pause menu, just above Save and Quit, and a way to close the game too just below. */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
	protected PauseScreenMixin(final Component title) {
		super(title);
	}

	@Unique
	private void couchcraft$goTo(final List<PlayerContext> destinations) {
		PlayerContext player = Couch.current();
		if (destinations.size() == 1) {
			this.minecraft.gui.setScreen(null);
			Reunion.go(this.minecraft, player, destinations.getFirst());
		} else {
			this.minecraft.gui.setScreen(new GoToScreen(this, player));
		}
	}

	@Inject(
		method = "createPauseMenu",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/CommonComponents;disconnectButtonLabel(Z)Lnet/minecraft/network/chat/Component;")
	)
	private void couchcraft$addCouchButton(final CallbackInfo ci, @Local final GridLayout.RowHelper helper) {
		helper.addChild(
			Button.builder(
					Component.translatable("couchcraft.menu.open"),
					button -> this.minecraft.gui.setScreen(new CouchScreen(this))
				)
				.width(204)
				.build(),
			2
		);

		List<PlayerContext> destinations = Couch.ready() ? Reunion.destinations(Couch.current()) : List.of();
		if (!destinations.isEmpty()) {
			Component text = destinations.size() == 1
				? Component.translatable("couchcraft.goto.one", destinations.getFirst().name())
				: Component.translatable("couchcraft.goto.several");
			helper.addChild(Button.builder(text, button -> this.couchcraft$goTo(destinations)).width(204).build(), 2);
		}
	}

	/** Only for P1, who has the window. With somebody else in the world it is on {@link LeaveWorldScreen}: half a window has no room for more. */
	@Inject(
		method = "createPauseMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout;arrangeElements()V")
	)
	private void couchcraft$addCloseGame(final CallbackInfo ci, @Local final GridLayout.RowHelper helper) {
		if (Couch.ready() && !Couch.isGuestActive() && this.minecraft.hasSingleplayerServer() && HostRelay.heir().isEmpty()) {
			helper.addChild(Button.builder(Component.translatable("couchcraft.menu.close_game"), button -> HostSeat.closeGame(this.minecraft)).width(204).build(), 2);
		}
	}
}
