package dev.couchcraft.mixin;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.gui.CraftScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** With a controller, a crafting table opens the list of what can be made. With the mouse it is the one of always. */
@Mixin(MenuScreens.class)
public abstract class MenuScreensMixin {
	@Inject(method = "create", at = @At("HEAD"), cancellable = true)
	private static void couchcraft$craftFromAList(
		final MenuType<?> type, final Minecraft minecraft, final int containerId, final Component title, final CallbackInfo ci
	) {
		PlayerContext player = Couch.current();
		if (type == MenuType.CRAFTING && player != null && player.controller.isInUse() && player.controls().craftFromList) {
			CraftingMenu menu = MenuType.CRAFTING.create(containerId, minecraft.player.getInventory());
			minecraft.player.containerMenu = menu;
			CraftScreen.open(minecraft, menu);
			ci.cancel();
		}
	}
}
