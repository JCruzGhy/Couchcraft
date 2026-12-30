package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.couchcraft.context.HostSeat;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CreateWorldScreen.class)
public abstract class CreateWorldScreenMixin extends Screen {
	protected CreateWorldScreenMixin(final Component title) {
		super(title);
	}

	@WrapMethod(method = "onCreate")
	private void couchcraft$askWhoPlays(final Operation<Void> original) {
		HostSeat.ask(this.minecraft, null, original::call, () -> this.minecraft.gui.setScreen(this));
	}
}
