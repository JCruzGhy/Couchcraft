package dev.couchcraft.mixin.access;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenInvoker {
	@Invoker("getHoveredSlot")
	@Nullable SlotWidget couchcraft$hoveredSlot();

	@Invoker("slotClicked")
	void couchcraft$clickSlot(SlotWidget slot, int slotId, int button, ContainerInput input);
}
