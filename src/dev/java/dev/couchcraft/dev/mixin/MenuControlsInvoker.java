package dev.couchcraft.dev.mixin;

import dev.couchcraft.input.MenuControls;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets a script put a controller's cursor where it wants. */
@Mixin(value = MenuControls.class, remap = false)
public interface MenuControlsInvoker {
	@Invoker("moveToMiddle")
	void couchcraft$moveToMiddle(Minecraft minecraft, ScreenRectangle place);
}
