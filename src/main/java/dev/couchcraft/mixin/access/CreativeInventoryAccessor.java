package dev.couchcraft.mixin.access;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeInventoryAccessor {
	@Accessor("CONTAINER")
	static SimpleContainer couchcraft$items() {
		throw new AssertionError();
	}

	@Mutable
	@Accessor("CONTAINER")
	static void couchcraft$setItems(final SimpleContainer items) {
		throw new AssertionError();
	}

	@Accessor("selectedTab")
	static CreativeModeTab couchcraft$tab() {
		throw new AssertionError();
	}

	@Accessor("selectedTab")
	static void couchcraft$setTab(final CreativeModeTab tab) {
		throw new AssertionError();
	}
}
