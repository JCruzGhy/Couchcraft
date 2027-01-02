package dev.couchcraft.input;

import dev.couchcraft.mixin.access.AbstractContainerScreenInvoker;
import dev.couchcraft.mixin.access.CreativeInventoryAccessor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import org.jspecify.annotations.Nullable;

/** The button prompts and the click must agree, even when the click changes what the cursor carries. */
enum SlotControls {
	DEFAULT(PadButton.X, PadButton.Y),
	STACK(PadButton.Y, PadButton.X),
	CATALOGUE(PadButton.Y, PadButton.X);

	final PadButton move;
	final PadButton split;

	SlotControls(final PadButton move, final PadButton split) {
		this.move = move;
		this.split = split;
	}

	static SlotControls at(final @Nullable Screen screen) {
		if (!(screen instanceof AbstractContainerScreen<?> container) || !container.getMenu().getCarried().isEmpty()) {
			return DEFAULT;
		}

		SlotWidget hovered = ((AbstractContainerScreenInvoker)container).couchcraft$hoveredSlot();
		if (hovered == null) {
			return DEFAULT;
		}

		if (screen instanceof CreativeModeInventoryScreen creative && !creative.isInventoryOpen()) {
			return hovered.slot().container == CreativeInventoryAccessor.couchcraft$items() ? CATALOGUE : DEFAULT;
		}

		// Moving a stack on the creative bin would empty the whole inventory.
		return screen instanceof CreativeModeInventoryScreen && !(hovered.slot().container instanceof Inventory) ? DEFAULT : STACK;
	}

	/** Creative shift-click fills the cursor. A number key copies the stack directly without replacing anything if the bar is full. */
	static void copyToHotbar(final Screen screen, final Inventory inventory) {
		AbstractContainerScreenInvoker container = (AbstractContainerScreenInvoker)screen;
		SlotWidget hovered = container.couchcraft$hoveredSlot();
		if (hovered != null && hovered.slot().hasItem()) {
			for (int index = 0; index < Inventory.getSelectionSize(); index++) {
				if (inventory.getItem(index).isEmpty()) {
					container.couchcraft$clickSlot(hovered, hovered.slot().index, index, ContainerInput.SWAP);
					return;
				}
			}
		}
	}
}
